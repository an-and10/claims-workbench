package com.protectyou.claims.message;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** Each test adds its own claim and repairer, and is rolled back. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MessageApiTest {

    private static final long CLAIM = 9201;
    private static final long UNKNOWN_CLAIM = 9999;
    private static final long REPAIRER = 9201;
    private static final String REQUEST_ID = "7f3b1c52-0d7e-4c55-9d0a-2f5c8e1b6a10";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;
    @TestBean
    private Clock clock;

    static Clock clock() {
        return Clock.fixed(Instant.parse("2026-12-24T09:00:00Z"), ZoneOffset.UTC);
    }

    @BeforeEach
    void addClaimAndRepairer() {
        jdbc.update("""
                INSERT INTO claim (id, version, claim_number, type, market, status, status_since, received_at,
                                   incident_date, incident_description, estimated_cost, policy_id, claimant_id,
                                   adjuster_id)
                VALUES (?, 3, 'T-MESSAGE', 'MOTOR', 'MARKET_1', 'IN_REVIEW', '2026-12-10T08:00:00Z',
                        '2026-12-01T08:00:00Z', '2026-12-01', 'Test incident', 2000.00,
                        (SELECT min(id) FROM policy), (SELECT min(id) FROM claimant), 1)
                """, CLAIM);
        jdbc.update("INSERT INTO repairer (id, name, trade) VALUES (?, 'Test Garage', 'MOTOR')", REPAIRER);
    }

    @Test
    void sendingReturnsTheMessageAsSending() throws Exception {
        String reply = send(CLAIM, REPAIRER, "Can you send an estimate?")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.length()").value(7))
                .andExpect(content().json("""
                        {
                          "repairer": { "id": 9201, "name": "Test Garage" },
                          "direction": "SENT",
                          "deliveryStatus": "SENDING",
                          "simulated": false,
                          "text": "Can you send an estimate?",
                          "at": "2026-12-24T09:00:00Z"
                        }
                        """))
                .andReturn().getResponse().getContentAsString();

        getThread(CLAIM).andExpect(content().json("[" + reply + "]", JsonCompareMode.STRICT));
    }

    @Test
    void sendingAddsAHistoryLineAndKeepsTheClaimVersion() throws Exception {
        send(CLAIM, REPAIRER, "Can you send an estimate?");

        mvc.perform(get("/api/claims/" + CLAIM + "/events"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(content().json("""
                        [{
                          "type": "MESSAGE_SENT",
                          "at": "2026-12-24T09:00:00Z",
                          "by": "Sample Adjuster",
                          "summary": "Message sent to Test Garage",
                          "reason": null
                        }]
                        """));
        mvc.perform(get("/api/claims/" + CLAIM)).andExpect(jsonPath("$.version").value(3));
    }

    @Test
    void sameRequestIdTwiceSavesOneMessage() throws Exception {
        String first = send(CLAIM, REPAIRER, "Can you send an estimate?")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        send(CLAIM, REPAIRER, "Can you send an estimate?")
                .andExpect(status().isOk())
                .andExpect(content().json(first, JsonCompareMode.STRICT));

        getThread(CLAIM).andExpect(jsonPath("$.length()").value(1));
        assertThat(countHistoryLines()).isEqualTo(1);
    }

    @Test
    void threadIsOldestFirst() throws Exception {
        addReply("Newer", "2026-12-23T10:00:00Z");
        addReply("Older", "2026-12-22T10:00:00Z");

        getThread(CLAIM)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].text").value("Older"))
                .andExpect(jsonPath("$[1].text").value("Newer"));
    }

    @Test
    void threadShowsOnlyThisClaimsMessages() throws Exception {
        long otherClaim = jdbc.queryForObject("SELECT min(id) FROM claim WHERE id <> ?", Long.class, CLAIM);
        addReply("About the test claim", "2026-12-23T10:00:00Z");

        getThread(CLAIM).andExpect(jsonPath("$.length()").value(1));
        getThread(otherClaim).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void blankTextIsRefused() throws Exception {
        assertTextRefused(" ", "Write a message.");
    }

    @Test
    void textCanHaveUpTo2000Characters() throws Exception {
        assertTextRefused("a".repeat(2001), "Use 2000 characters or fewer.");

        send(CLAIM, REPAIRER, "a".repeat(2000)).andExpect(status().isCreated());
    }

    @Test
    void requestIdAndRepairerAreRequired() throws Exception {
        mvc.perform(post("/api/claims/" + CLAIM + "/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "text": "Hello" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.length()").value(2))
                .andExpect(content().json("""
                        {
                          "code": "INVALID_INPUT",
                          "fieldErrors": [
                            { "field": "requestId", "message": "Reload the claim and try again." },
                            { "field": "repairerId", "message": "Choose a repairer." }
                          ]
                        }
                        """));
    }

    @Test
    void unknownClaimIsNotFound() throws Exception {
        assertNotFound(send(UNKNOWN_CLAIM, REPAIRER, "Hello"), "We could not find this claim.");
        assertNotFound(getThread(UNKNOWN_CLAIM), "We could not find this claim.");
    }

    @Test
    void unknownRepairerIsNotFound() throws Exception {
        assertNotFound(send(CLAIM, 9999, "Hello"), "We could not find this repairer.");
    }

    @Test
    void sampleRepairersCoverBothTradesInNameOrder() throws Exception {
        jdbc.update("DELETE FROM repairer WHERE id = ?", REPAIRER);

        mvc.perform(get("/api/repairers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").isNumber())
                .andExpect(jsonPath("$[0].name").value("Always Fails Garage"))
                .andExpect(jsonPath("$[1].name").value("Example Body Shop"))
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(content().json("""
                        [
                          { "name": "Always Fails Garage", "trade": "MOTOR" },
                          { "name": "Example Body Shop", "trade": "MOTOR" },
                          { "name": "Example Roofing", "trade": "PROPERTY" },
                          { "name": "Sample Building Repairs", "trade": "PROPERTY" },
                          { "name": "Sample Motor Garage", "trade": "MOTOR" }
                        ]
                        """));
    }

    private ResultActions send(long claimId, long repairerId, String text) throws Exception {
        return mvc.perform(post("/api/claims/" + claimId + "/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "requestId": "%s", "repairerId": %d, "text": "%s" }
                        """.formatted(REQUEST_ID, repairerId, text)));
    }

    private ResultActions getThread(long claimId) throws Exception {
        return mvc.perform(get("/api/claims/" + claimId + "/messages"));
    }

    private void assertTextRefused(String text, String message) throws Exception {
        send(CLAIM, REPAIRER, text)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.fieldErrors.length()").value(1))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("text"))
                .andExpect(jsonPath("$.fieldErrors[0].message").value(message));
    }

    private static void assertNotFound(ResultActions reply, String message) throws Exception {
        reply.andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value(message));
    }

    private void addReply(String text, String at) {
        jdbc.update("""
                INSERT INTO message (claim_id, repairer_id, direction, text, created_at, simulated)
                VALUES (?, ?, 'RECEIVED', ?, ?::timestamptz, true)
                """, CLAIM, REPAIRER, text, at);
    }

    private int countHistoryLines() {
        return jdbc.queryForObject("SELECT count(*) FROM claim_event WHERE claim_id = ?", Integer.class, CLAIM);
    }
}
