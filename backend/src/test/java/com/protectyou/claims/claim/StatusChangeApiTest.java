package com.protectyou.claims.claim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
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

/** Each test adds its own claim at version 3 and is rolled back. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StatusChangeApiTest {

    private static final long CLAIM = 9001;

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;
    @TestBean
    private Clock clock;

    static Clock clock() {
        return Clock.fixed(Instant.parse("2026-12-24T09:00:00Z"), ZoneOffset.UTC);
    }

    @Test
    void replyIsTheUpdatedClaim() throws Exception {
        addClaim("IN_REVIEW");

        changeStatus("""
                { "toStatus": "APPROVED", "version": 3 }
                """)
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                          "id": 9001,
                          "version": 4,
                          "status": "APPROVED",
                          "statusSince": "2026-12-24T09:00:00Z",
                          "dueAt": "2027-01-03T09:00:00Z",
                          "overdue": false,
                          "outstanding": { "amount": "1250.00", "currency": "INR" },
                          "allowedMoves": [{ "toStatus": "CLOSED", "reasonRequired": false }]
                        }
                        """));
    }

    @ParameterizedTest
    @CsvSource({
            "NEW,       IN_REVIEW, ,                 Moved from New to In review",
            "IN_REVIEW, WAITING,   ,                 Moved from In review to Waiting",
            "WAITING,   IN_REVIEW, ,                 Moved from Waiting to In review",
            "IN_REVIEW, APPROVED,  ,                 Moved from In review to Approved",
            "IN_REVIEW, REJECTED,  Not covered.,     Moved from In review to Rejected",
            "APPROVED,  CLOSED,    ,                 Moved from Approved to Closed",
            "REJECTED,  CLOSED,    ,                 Moved from Rejected to Closed",
            "CLOSED,    IN_REVIEW, More damage.,     Moved from Closed to In review"
    })
    void everyAllowedMoveAddsOneHistoryLine(String from, String to, String reason, String summary) throws Exception {
        addClaim(from);
        String reasonField = reason == null ? "" : "\"reason\": \"" + reason + "\",";

        changeStatus("{ \"toStatus\": \"" + to + "\", " + reasonField + " \"version\": 3 }")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(to));

        mvc.perform(get("/api/claims/" + CLAIM + "/events"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("STATUS_CHANGED"))
                .andExpect(jsonPath("$[0].at").value("2026-12-24T09:00:00Z"))
                .andExpect(jsonPath("$[0].by").value("Sample Adjuster"))
                .andExpect(jsonPath("$[0].summary").value(summary))
                .andExpect(jsonPath("$[0].reason").value(reason));
    }

    @Test
    void moveThatIsNotInTheTableIsRefused() throws Exception {
        addClaim("NEW");

        changeStatus("""
                { "toStatus": "APPROVED", "version": 3 }
                """)
                .andExpect(status().isConflict())
                .andExpect(content().json("""
                        {
                          "code": "MOVE_NOT_ALLOWED",
                          "message": "This claim is New, so it cannot be moved to Approved. Possible next: In review.",
                          "fieldErrors": []
                        }
                        """, JsonCompareMode.STRICT));
        assertNothingSaved("NEW");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{ \"toStatus\": \"REJECTED\", \"version\": 3 }",
            "{ \"toStatus\": \"REJECTED\", \"reason\": \"  \", \"version\": 3 }"
    })
    void rejectingWithoutAReasonIsRefused(String request) throws Exception {
        addClaim("IN_REVIEW");

        assertReasonMissing(changeStatus(request));
        assertNothingSaved("IN_REVIEW");
    }

    @Test
    void reopeningWithoutAReasonIsRefused() throws Exception {
        addClaim("CLOSED");

        assertReasonMissing(changeStatus("""
                { "toStatus": "IN_REVIEW", "version": 3 }
                """));
        assertNothingSaved("CLOSED");
    }

    @Test
    void outOfDateVersionIsRefused() throws Exception {
        addClaim("IN_REVIEW");

        assertClaimChanged(changeStatus("""
                { "toStatus": "APPROVED", "version": 2 }
                """));
        assertNothingSaved("IN_REVIEW");
    }

    /** From Closed, the first move is not allowed and the second one needs a reason. */
    @ParameterizedTest
    @ValueSource(strings = {"APPROVED", "IN_REVIEW"})
    void outOfDateVersionIsReportedBeforeAnyOtherProblem(String toStatus) throws Exception {
        addClaim("CLOSED");

        assertClaimChanged(changeStatus("{ \"toStatus\": \"" + toStatus + "\", \"version\": 2 }"));
    }

    @Test
    void statusAndVersionAreRequired() throws Exception {
        addClaim("NEW");

        changeStatus("{}")
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {
                          "code": "INVALID_INPUT",
                          "fieldErrors": [
                            { "field": "toStatus", "message": "Choose a status." },
                            { "field": "version", "message": "Reload the claim and try again." }
                          ]
                        }
                        """));
    }

    @Test
    void unknownClaimIsNotFound() throws Exception {
        changeStatus("""
                { "toStatus": "IN_REVIEW", "version": 0 }
                """)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    private ResultActions changeStatus(String request) throws Exception {
        return mvc.perform(post("/api/claims/" + CLAIM + "/status-changes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request));
    }

    private void assertReasonMissing(ResultActions reply) throws Exception {
        reply.andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {
                          "code": "INVALID_INPUT",
                          "message": "Some values are not valid. Correct them and try again.",
                          "fieldErrors": [{ "field": "reason", "message": "Give a reason." }]
                        }
                        """, JsonCompareMode.STRICT));
    }

    private void assertClaimChanged(ResultActions reply) throws Exception {
        reply.andExpect(status().isConflict())
                .andExpect(content().json("""
                        {
                          "code": "CLAIM_CHANGED",
                          "message": "This claim has changed since you opened it. Check the latest details, then decide again.",
                          "fieldErrors": []
                        }
                        """, JsonCompareMode.STRICT));
    }

    private void assertNothingSaved(String expectedStatus) {
        assertThat(jdbc.queryForMap("SELECT status, version FROM claim WHERE id = ?", CLAIM))
                .containsEntry("status", expectedStatus)
                .containsEntry("version", 3L);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM claim_event WHERE claim_id = ?", Integer.class, CLAIM))
                .isZero();
    }

    private void addClaim(String status) {
        jdbc.update("""
                INSERT INTO claim (id, version, claim_number, type, market, status, status_since, received_at,
                                   incident_date, incident_description, estimated_cost, paid, policy_id, claimant_id,
                                   adjuster_id)
                VALUES (?, 3, 'T-STATUS', 'MOTOR', 'MARKET_1', ?, '2026-12-10T08:00:00Z', '2026-12-01T08:00:00Z',
                        '2026-12-01', 'Test incident', 2000.00, 750.00, (SELECT min(id) FROM policy),
                        (SELECT min(id) FROM claimant), 1)
                """, CLAIM, status);
    }
}
