package com.protectyou.claims.claim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import java.sql.Connection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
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
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

/** Really saves, unlike the other tests, because it checks what is kept. So it removes its own claim afterwards. */
@SpringBootTest
@AutoConfigureMockMvc
class StatusChangeTransactionTest {

    private static final long CLAIM = 9101;

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private DataSource dataSource;
    @MockitoSpyBean
    private ClaimEventRepository events;

    @BeforeEach
    void addClaim() {
        removeClaim();
        jdbc.update("""
                INSERT INTO claim (id, version, claim_number, type, market, status, status_since, received_at,
                                   incident_date, incident_description, estimated_cost, policy_id, claimant_id,
                                   adjuster_id)
                VALUES (?, 3, 'T-SAVED', 'MOTOR', 'MARKET_1', 'IN_REVIEW', '2026-12-10T08:00:00Z',
                        '2026-12-01T08:00:00Z', '2026-12-01', 'Test incident', 2000.00,
                        (SELECT min(id) FROM policy), (SELECT min(id) FROM claimant), 1)
                """, CLAIM);
    }

    @AfterEach
    void removeClaim() {
        jdbc.update("DELETE FROM claim_event WHERE claim_id = ?", CLAIM);
        jdbc.update("DELETE FROM claim WHERE id = ?", CLAIM);
    }

    /** The reply is built before the save is final, so check that it is exactly what was saved. */
    @Test
    void replyIsTheSameAsTheClaimReadAfterwards() throws Exception {
        String reply = moveTo("APPROVED").getContentAsString();

        mvc.perform(get("/api/claims/" + CLAIM))
                .andExpect(content().json(reply, JsonCompareMode.STRICT));
    }

    @Test
    void nothingIsSavedWhenTheHistoryLineFails() throws Exception {
        AtomicReference<String> statusBeforeFailure = new AtomicReference<>();
        doAnswer(call -> {
            statusBeforeFailure.set(readStatus());
            throw new IllegalStateException("history failed");
        }).when(events).save(any());

        MockHttpServletResponse reply = moveTo("APPROVED");

        assertThat(reply.getStatus()).isEqualTo(500);
        assertThat(statusBeforeFailure).hasValue("APPROVED"); // Already written, so it must have been undone.
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM claim
                WHERE id = ? AND status = 'IN_REVIEW' AND version = 3 AND status_since = '2026-12-10T08:00:00Z'
                """, Integer.class, CLAIM)).isEqualTo(1);
        assertThat(countHistoryLines()).isZero();
    }

    /**
     * Holding the claim's row lets both requests read version 3, then makes both wait to save. So they really
     * overlap every time, instead of one finishing before the other starts.
     */
    @Test
    void onlyOneOfTwoChangesAtTheSameMomentIsSaved() throws Exception {
        CompletableFuture<MockHttpServletResponse> approve;
        CompletableFuture<MockHttpServletResponse> wait;
        try (Connection holder = dataSource.getConnection()) {
            holder.setAutoCommit(false);
            holder.createStatement().execute("SELECT id FROM claim WHERE id = " + CLAIM + " FOR UPDATE");
            approve = CompletableFuture.supplyAsync(() -> moveTo("APPROVED"));
            wait = CompletableFuture.supplyAsync(() -> moveTo("WAITING"));
            await().until(() -> countRequestsWaitingToSave() == 2);
            holder.rollback();
        }

        List<MockHttpServletResponse> replies = List.of(approve.get(), wait.get());

        assertThat(replies).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(200, 409);
        MockHttpServletResponse refused = replies.get(0).getStatus() == 409 ? replies.get(0) : replies.get(1);
        assertThat(refused.getContentAsString()).contains("CLAIM_CHANGED");
        assertThat(jdbc.queryForObject("SELECT version FROM claim WHERE id = ?", Long.class, CLAIM)).isEqualTo(4);
        assertThat(countHistoryLines()).isEqualTo(1);
    }

    private MockHttpServletResponse moveTo(String status) {
        try {
            return mvc.perform(post("/api/claims/" + CLAIM + "/status-changes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{ \"toStatus\": \"" + status + "\", \"version\": 3 }"))
                    .andReturn().getResponse();
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }

    private String readStatus() {
        return jdbc.queryForObject("SELECT status FROM claim WHERE id = ?", String.class, CLAIM);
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
