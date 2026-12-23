package com.protectyou.claims.claim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManagerFactory;
import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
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

/** Uses its own adjuster and claims at a fixed time, so the sample data does not matter. */
@SpringBootTest(properties = "claims.sample-adjuster-id=9000")
@AutoConfigureMockMvc
@Transactional
class CaseloadApiTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private EntityManagerFactory entityManagerFactory;
    @TestBean
    private Clock clock;

    static Clock clock() {
        return Clock.fixed(Instant.parse("2026-12-24T09:00:00Z"), ZoneOffset.UTC);
    }

    @BeforeEach
    void addCaseload() {
        jdbc.update("INSERT INTO adjuster (id, name) VALUES (9000, 'Test Adjuster'), (9001, 'Other Adjuster')");
        jdbc.update("""
                INSERT INTO claimant (id, name, email, phone) VALUES
                    (9000, 'Ann Test', 'ann@example.com', '000'),
                    (9001, 'Bob 100%_Sure', 'bob@example.com', '000')
                """);
        // The comment on each line is the date the time limit runs out.
        addClaim(9001, "T-CLOSED", "MOTOR", "MARKET_1", "CLOSED", "2026-01-01T08:00:00Z", 9000); // none
        addClaim(9002, "T-NEW", "MOTOR", "MARKET_1", "NEW", "2026-12-24T08:00:00Z", 9000); // 25 December
        addClaim(9003, "T-APPROVED", "PROPERTY", "MARKET_2", "APPROVED", "2026-12-16T08:00:00Z", 9000); // 26 December
        addClaim(9004, "T-WAITING", "MOTOR", "MARKET_2", "WAITING", "2026-12-10T08:00:00Z", 9001); // 17 December
        addClaim(9005, "T-REJECTED", "PROPERTY", "MARKET_1", "REJECTED", "2026-12-18T08:00:00Z", 9000); // 20 December
        addClaim(9006, "T-REVIEW", "MOTOR", "MARKET_1", "IN_REVIEW", "2026-12-22T08:00:00Z", 9000); // 27 December
        // Handled by someone else, so it must never appear.
        addClaim(9007, "T-OTHER", "MOTOR", "MARKET_1", "NEW", "2026-12-01T08:00:00Z", 9000);
        jdbc.update("UPDATE claim SET adjuster_id = 9001 WHERE id = 9007");
    }

    @Test
    void replyMatchesTheContract() throws Exception {
        getCaseload("status=WAITING").andExpect(status().isOk()).andExpect(content().json("""
                {
                  "items": [{
                    "id": 9004,
                    "claimNumber": "T-WAITING",
                    "type": "MOTOR",
                    "market": "MARKET_2",
                    "claimantName": "Bob 100%_Sure",
                    "status": "WAITING",
                    "statusSince": "2026-12-10T08:00:00Z",
                    "dueAt": "2026-12-17T08:00:00Z",
                    "overdue": true,
                    "outstanding": { "amount": "1250.00", "currency": "INR" }
                  }],
                  "page": 0, "size": 20, "totalItems": 1
                }
                """, JsonCompareMode.STRICT));
    }

    @Test
    void closedClaimHasNoDueDateAndNothingOutstanding() throws Exception {
        getCaseload("status=CLOSED")
                .andExpect(jsonPath("$.items[0].dueAt").value((Object) null))
                .andExpect(jsonPath("$.items[0].overdue").value(false))
                .andExpect(jsonPath("$.items[0].outstanding.amount").value("0.00"));
    }

    @Test
    void showsMostUrgentFirstAndClosedLast() throws Exception {
        assertClaims("", "T-WAITING", "T-REJECTED", "T-NEW", "T-APPROVED", "T-REVIEW", "T-CLOSED");
    }

    /**
     * The due date rule exists twice: for the reply and for the sort. The due dates are close together, so
     * changing only one of them fails here. They fall in the hour that a clock change repeats in most of Europe.
     */
    @Test
    void sortsEveryStatusByTheDueDateItShows() throws Exception {
        setStatusSince("T-REVIEW", "2026-10-20T00:59:58Z");
        setStatusSince("T-REJECTED", "2026-10-23T00:59:59Z");
        setStatusSince("T-WAITING", "2026-10-18T01:00:00Z");
        setStatusSince("T-APPROVED", "2026-10-15T01:00:01Z");
        setStatusSince("T-NEW", "2026-10-24T01:00:02Z");

        assertClaims("", "T-REVIEW", "T-REJECTED", "T-WAITING", "T-APPROVED", "T-NEW", "T-CLOSED")
                .andExpect(jsonPath("$.items[*].dueAt", contains("2026-10-25T00:59:58Z", "2026-10-25T00:59:59Z",
                        "2026-10-25T01:00:00Z", "2026-10-25T01:00:01Z", "2026-10-25T01:00:02Z", null)));
    }

    /** The due date sort depends on it: see application.properties. */
    @Test
    void databaseWorksInUtcWhereverTheServerRuns() {
        assertThat(jdbc.queryForObject("SHOW TIME ZONE", String.class)).isEqualTo("UTC");
    }

    @Test
    void newestShowsMostRecentlyReceivedFirst() throws Exception {
        jdbc.update("UPDATE claim SET received_at = '2026-01-03T08:00:00Z' WHERE claim_number = 'T-WAITING'");
        jdbc.update("UPDATE claim SET received_at = '2026-01-02T08:00:00Z' WHERE claim_number = 'T-NEW'");

        assertClaims("sort=newest", "T-WAITING", "T-NEW", "T-REVIEW", "T-REJECTED", "T-APPROVED", "T-CLOSED");
    }

    @Test
    void claimsWithTheSameDueDateKeepAFixedOrder() throws Exception {
        jdbc.update("UPDATE claim SET status = 'NEW', status_since = '2026-12-24T08:00:00Z' WHERE adjuster_id = 9000");

        assertClaims("size=4", "T-CLOSED", "T-NEW", "T-APPROVED", "T-WAITING");
        assertClaims("size=4&page=1", "T-REJECTED", "T-REVIEW");
    }

    @Test
    void pagesThroughTheSortedCaseload() throws Exception {
        assertClaims("size=2&page=1", "T-NEW", "T-APPROVED")
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalItems").value(6));
        getCaseload("size=2&page=9")
                .andExpect(jsonPath("$.items", empty()))
                .andExpect(jsonPath("$.totalItems").value(6));
    }

    @Test
    void filtersCanBeCombined() throws Exception {
        assertClaims("type=PROPERTY", "T-REJECTED", "T-APPROVED");
        assertClaims("market=MARKET_2", "T-WAITING", "T-APPROVED");
        assertClaims("type=PROPERTY&market=MARKET_2", "T-APPROVED");
    }

    @Test
    void searchesClaimNumberAndClaimantNameInAnyCase() throws Exception {
        assertClaims("search=t-rev", "T-REVIEW");
        assertClaims("search=BOB", "T-WAITING");
    }

    @Test
    void searchFindsAnAccentedName() throws Exception {
        jdbc.update("UPDATE claimant SET name = 'Zoë ÉCLAIR' WHERE id = 9001");

        assertClaims("search=%C3%89CLAIR", "T-WAITING");
    }

    @Test
    void searchNeverFindsAClaimOfAnotherAdjuster() throws Exception {
        getCaseload("search=T-OTHER").andExpect(jsonPath("$.totalItems").value(0));
    }

    @Test
    void loadsAPageWithoutAQueryForEachClaim() throws Exception {
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();

        // These two claims have different claimants.
        assertClaims("size=2", "T-WAITING", "T-REJECTED");

        // One query for the claims with their claimants, one for the total.
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(2);
        statistics.setStatisticsEnabled(false);
    }

    @Test
    void searchTreatsWildcardsAsPlainText() throws Exception {
        assertClaims("search=%25_", "T-WAITING");
        getCaseload("search=T_NEW").andExpect(jsonPath("$.items", empty()));
        getCaseload("search=%5C").andExpect(jsonPath("$.items", empty()));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "status=OPEN     | status | Use one of: NEW, IN_REVIEW, WAITING, APPROVED, REJECTED, CLOSED.",
            "search=%00      | search | Remove the unreadable character.",
            "type=TRAVEL     | type   | Use one of: MOTOR, PROPERTY.",
            "sort=oldest     | sort   | Use one of: urgency, newest.",
            "page=-1         | page   | The page number starts at 0.",
            "page=2147483647 | page   | The page number is too high.",
            "page=two        | page   | Enter a whole number.",
            "size=0          | size   | Show between 1 and 100 claims on a page.",
            "size=101        | size   | Show between 1 and 100 claims on a page."
    })
    void refusesInvalidInput(String query, String field, String message) throws Exception {
        getCaseload(query)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.message").value("Some values are not valid. Correct them and try again."))
                .andExpect(jsonPath("$.fieldErrors.length()").value(1))
                .andExpect(jsonPath("$.fieldErrors[0].field").value(field))
                .andExpect(jsonPath("$.fieldErrors[0].message").value(message));
    }

    @Test
    void errorsAreJsonEvenWhenTheCallerAsksForHtml() throws Exception {
        mvc.perform(get("/api/claims?status=OPEN").accept(MediaType.TEXT_HTML))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }

    @Test
    void reportsSeveralInvalidValuesTogether() throws Exception {
        getCaseload("sort=oldest&size=0").andExpect(jsonPath("$.fieldErrors.length()").value(2));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/unknown", "/unknown"})
    void unknownAddressIsNotFound(String url) throws Exception {
        mvc.perform(get(url))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.fieldErrors", empty()));
    }

    private void addClaim(long id, String claimNumber, String type, String market, String status,
            String statusSince, long claimantId) {
        jdbc.update("""
                INSERT INTO claim (id, claim_number, type, market, status, status_since, received_at, incident_date,
                                   incident_description, currency, estimated_cost, paid, policy_id, claimant_id,
                                   adjuster_id)
                VALUES (?, ?, ?, ?, ?, ?::timestamptz, '2026-01-01T08:00:00Z', '2026-01-01', 'Test incident', 'INR',
                        2000.00, 750.00, (SELECT min(id) FROM policy), ?, 9000)
                """, id, claimNumber, type, market, status, statusSince, claimantId);
    }

    private void setStatusSince(String claimNumber, String statusSince) {
        jdbc.update("UPDATE claim SET status_since = ?::timestamptz WHERE claim_number = ?", statusSince, claimNumber);
    }

    private ResultActions getCaseload(String query) throws Exception {
        return mvc.perform(get(URI.create("/api/claims?" + query)));
    }

    private ResultActions assertClaims(String query, String... claimNumbers) throws Exception {
        return getCaseload(query)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].claimNumber", contains(claimNumbers)));
    }
}
