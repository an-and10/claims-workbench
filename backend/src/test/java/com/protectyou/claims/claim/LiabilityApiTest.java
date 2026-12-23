package com.protectyou.claims.claim;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Uses its own adjusters, who start with no claims, so the sample data does not matter. */
@SpringBootTest(properties = "claims.sample-adjuster-id=9000")
@AutoConfigureMockMvc
@Transactional
class LiabilityApiTest {

    private static final long CURRENT_ADJUSTER = 9000;
    private static final long OTHER_ADJUSTER = 9001;

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void addAdjusters() {
        jdbc.update("INSERT INTO adjuster (id, name) VALUES (9000, 'Test Adjuster'), (9001, 'Other Adjuster')");
    }

    @Test
    void addsUpEveryOpenClaimAndIncludesTheApprovedPart() throws Exception {
        addClaim("NEW", "1000.00", "0.00", CURRENT_ADJUSTER);
        addClaim("IN_REVIEW", "2000.50", "500.25", CURRENT_ADJUSTER);
        addClaim("WAITING", "300.00", "100.00", CURRENT_ADJUSTER);
        addClaim("APPROVED", "5000.00", "1000.00", CURRENT_ADJUSTER);

        assertSummary("6700.25", "4000.00", 4);
    }

    @Test
    void rejectedAndClosedClaimsCountAsZero() throws Exception {
        addClaim("NEW", "1000.00", "0.00", CURRENT_ADJUSTER);
        addClaim("REJECTED", "2000.00", "0.00", CURRENT_ADJUSTER);
        addClaim("CLOSED", "3000.00", "500.00", CURRENT_ADJUSTER);

        assertSummary("1000.00", "0.00", 1);
    }

    /** The overpaid claim is still open, but must not lower the total of the others. */
    @Test
    void claimPaidAboveItsEstimateCountsAsZero() throws Exception {
        addClaim("APPROVED", "1000.00", "1500.00", CURRENT_ADJUSTER);
        addClaim("APPROVED", "2000.00", "0.00", CURRENT_ADJUSTER);

        assertSummary("2000.00", "2000.00", 2);
    }

    @Test
    void leavesOutClaimsOfAnotherAdjuster() throws Exception {
        addClaim("NEW", "1000.00", "0.00", CURRENT_ADJUSTER);
        addClaim("APPROVED", "9000.00", "0.00", OTHER_ADJUSTER);

        assertSummary("1000.00", "0.00", 1);
    }

    @Test
    void emptyCaseloadOwesNothing() throws Exception {
        assertSummary("0.00", "0.00", 0);
    }

    private void addClaim(String status, String estimatedCost, String paid, long adjusterId) {
        jdbc.update("""
                INSERT INTO claim (claim_number, type, market, status, status_since, received_at, incident_date,
                                   incident_description, currency, estimated_cost, paid, policy_id, claimant_id,
                                   adjuster_id)
                VALUES ('T-' || gen_random_uuid()::varchar(20), 'MOTOR', 'MARKET_1', ?, now(), now(), '2026-01-01',
                        'Test incident', 'INR', ?::numeric, ?::numeric, (SELECT min(id) FROM policy),
                        (SELECT min(id) FROM claimant), ?)
                """, status, estimatedCost, paid, adjusterId);
    }

    private void assertSummary(String outstanding, String approvedPart, int openClaims) throws Exception {
        mvc.perform(get("/api/liability-summary"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        { "currency": "INR", "outstanding": "%s", "approvedPart": "%s", "openClaims": %d }
                        """.formatted(outstanding, approvedPart, openClaims), JsonCompareMode.STRICT));
    }
}
