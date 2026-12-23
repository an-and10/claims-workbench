package com.protectyou.claims.message;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.protectyou.claims.claim.ClaimHistory;
import java.sql.Connection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Really saves, because it checks what is kept, and removes its own claim afterwards. The timer is off in
 * tests, so each test runs the background job itself.
 */
@SpringBootTest
@AutoConfigureMockMvc
class MessageDeliveryTest {

    private static final long CLAIM = 9301;
    private static final String WORKING = "Sample Motor Garage";
    private static final String FAILING = "Always Fails Garage";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private DataSource dataSource;
    @Autowired
    private DeliveryJob job;
    @MockitoSpyBean
    private RepairerSystem repairerSystem;
    @MockitoSpyBean
    private ClaimHistory claimHistory;

    @BeforeEach
    void addClaim() {
        removeClaim();
        jdbc.update("""
                INSERT INTO claim (id, claim_number, type, market, status, status_since, received_at, incident_date,
                                   incident_description, estimated_cost, policy_id, claimant_id, adjuster_id)
                VALUES (?, 'T-DELIVERY', 'MOTOR', 'MARKET_1', 'IN_REVIEW', '2026-12-10T08:00:00Z',
                        '2026-12-01T08:00:00Z', '2026-12-01', 'Test incident', 2000.00,
                        (SELECT min(id) FROM policy), (SELECT min(id) FROM claimant), 1)
                """, CLAIM);
    }

    @AfterEach
    void removeClaim() {
        jdbc.update("DELETE FROM message WHERE claim_id = ?", CLAIM);
        jdbc.update("DELETE FROM claim_event WHERE claim_id = ?", CLAIM);
        jdbc.update("DELETE FROM claim WHERE id = ?", CLAIM);
    }

    @Test
    void deliveredMessageIsSentAndGetsASimulatedReply() throws Exception {
        send(WORKING, UUID.randomUUID());
        assertThat(deliveryStatusOf(WORKING)).isEqualTo("SENDING");

        job.deliverWaitingMessages();

        getThread()
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(content().json("""
                        [
                          { "direction": "SENT", "deliveryStatus": "SENT", "simulated": false },
                          { "direction": "RECEIVED", "deliveryStatus": null, "simulated": true,
                            "repairer": { "name": "Sample Motor Garage" } }
                        ]
                        """));
        mvc.perform(get("/api/claims/" + CLAIM + "/events"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].type").value("MESSAGE_RECEIVED"))
                .andExpect(jsonPath("$[0].by").value(WORKING))
                .andExpect(jsonPath("$[0].summary").value("Message received from Sample Motor Garage"));
    }

    @Test
    void messageIsFailedAfterThreeAttempts() {
        send(FAILING, UUID.randomUUID());

        job.deliverWaitingMessages();
        job.deliverWaitingMessages();
        assertThat(deliveryStatusOf(FAILING)).isEqualTo("SENDING");

        job.deliverWaitingMessages();
        assertThat(deliveryStatusOf(FAILING)).isEqualTo("FAILED");

        job.deliverWaitingMessages();
        verify(repairerSystem, times(3)).deliver(any()); // Not tried again after it failed.
    }

    @Test
    void failingMessageDoesNotStopTheNextOne() {
        send(FAILING, UUID.randomUUID());
        send(WORKING, UUID.randomUUID());

        job.deliverWaitingMessages();

        assertThat(deliveryStatusOf(FAILING)).isEqualTo("SENDING");
        assertThat(deliveryStatusOf(WORKING)).isEqualTo("SENT");
    }

    /** The row is all that is left of a message after a restart, so the job must need nothing else. */
    @Test
    void messageSavedBeforeARestartIsStillDelivered() {
        jdbc.update("""
                INSERT INTO message (claim_id, repairer_id, direction, text, created_at, simulated, request_id,
                                     delivery_status, delivery_attempts)
                VALUES (?, (SELECT id FROM repairer WHERE name = ?), 'SENT', 'Saved earlier', '2026-12-20T08:00:00Z',
                        false, gen_random_uuid(), 'SENDING', 1)
                """, CLAIM, WORKING);

        job.deliverWaitingMessages();

        assertThat(deliveryStatusOf(WORKING)).isEqualTo("SENT");
    }

    @Test
    void noTransactionIsOpenDuringDelivery() {
        AtomicBoolean transactionOpen = new AtomicBoolean(true);
        doAnswer(call -> {
            transactionOpen.set(TransactionSynchronizationManager.isActualTransactionActive());
            return call.callRealMethod();
        }).when(repairerSystem).deliver(any());
        send(WORKING, UUID.randomUUID());

        job.deliverWaitingMessages();

        assertThat(transactionOpen).isFalse();
    }

    @Test
    void messageIsNotSavedWhenItsHistoryLineFails() {
        AtomicInteger messagesBeforeFailure = new AtomicInteger();
        doAnswer(call -> {
            messagesBeforeFailure.set(countMessages());
            throw new IllegalStateException("history failed");
        }).when(claimHistory).addMessageSent(anyLong(), anyString(), any());

        MockHttpServletResponse reply = send(WORKING, UUID.randomUUID());

        assertThat(reply.getStatus()).isEqualTo(500);
        assertThat(messagesBeforeFailure).hasValue(1); // Already written, so it must have been undone.
        assertThat(countMessages()).isZero();
        assertThat(countHistoryLines()).isZero();
    }

    @Test
    void messageStaysSendingWithoutAReplyWhenTheResultCannotBeSaved() {
        doThrow(new IllegalStateException("history failed"))
                .when(claimHistory).addMessageReceived(anyLong(), anyString(), any());
        send(WORKING, UUID.randomUUID());

        job.deliverWaitingMessages();

        assertThat(deliveryStatusOf(WORKING)).isEqualTo("SENDING");
        assertThat(countMessages()).isEqualTo(1);
    }

    /**
     * Holding the repairer's row makes both requests wait while they save. So they really overlap every time,
     * instead of one finishing before the other starts.
     */
    @Test
    void sameRequestTwiceAtTheSameMomentSavesOneMessage() throws Exception {
        UUID requestId = UUID.randomUUID();
        CompletableFuture<MockHttpServletResponse> first;
        CompletableFuture<MockHttpServletResponse> second;
        try (Connection holder = dataSource.getConnection()) {
            holder.setAutoCommit(false);
            holder.createStatement().execute(
                    "SELECT id FROM repairer WHERE name = '" + WORKING + "' FOR UPDATE");
            first = CompletableFuture.supplyAsync(() -> send(WORKING, requestId));
            second = CompletableFuture.supplyAsync(() -> send(WORKING, requestId));
            await().until(() -> countRequestsWaitingToSave() == 2);
            holder.rollback();
        }

        List<MockHttpServletResponse> replies = List.of(first.get(), second.get());

        assertThat(replies).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(201, 200);
        assertThat(first.get().getContentAsString()).isEqualTo(second.get().getContentAsString());
        assertThat(countMessages()).isEqualTo(1);
        assertThat(countHistoryLines()).isEqualTo(1);
    }

    private MockHttpServletResponse send(String repairerName, UUID requestId) {
        long repairerId = jdbc.queryForObject("SELECT id FROM repairer WHERE name = ?", Long.class, repairerName);
        try {
            return mvc.perform(post("/api/claims/" + CLAIM + "/messages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            { "requestId": "%s", "repairerId": %d, "text": "Can you send an estimate?" }
                            """.formatted(requestId, repairerId)))
                    .andReturn().getResponse();
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }

    private ResultActions getThread() throws Exception {
        return mvc.perform(get("/api/claims/" + CLAIM + "/messages"));
    }

    private String deliveryStatusOf(String repairerName) {
        return jdbc.queryForObject("""
                SELECT delivery_status FROM message JOIN repairer ON repairer.id = message.repairer_id
                WHERE claim_id = ? AND direction = 'SENT' AND name = ?
                """, String.class, CLAIM, repairerName);
    }

    private int countMessages() {
        return jdbc.queryForObject("SELECT count(*) FROM message WHERE claim_id = ?", Integer.class, CLAIM);
    }

    private int countHistoryLines() {
        return jdbc.queryForObject("SELECT count(*) FROM claim_event WHERE claim_id = ?", Integer.class, CLAIM);
    }

    private int countRequestsWaitingToSave() {
        return jdbc.queryForObject("""
                SELECT count(*) FROM pg_stat_activity
                WHERE datname = current_database() AND wait_event_type = 'Lock'
                """, Integer.class);
    }
}
