package com.protectyou.claims.claim;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Uses its own claims at a fixed time, so the sample data does not matter. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClaimApiTest {

    private static final long MOTOR_CLAIM = 9001;
    private static final long PROPERTY_CLAIM = 9002;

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
    void addClaims() {
        jdbc.update("INSERT INTO adjuster (id, name) VALUES (9000, 'Test Adjuster')");
        jdbc.update("INSERT INTO claimant (id, name, email, phone) VALUES (9000, 'Ann Test', 'ann@example.com', '000')");
        jdbc.update("""
                INSERT INTO policy (id, policy_number, valid_from, valid_to)
                VALUES (9000, 'T-POLICY', '2026-01-01', '2026-12-31')
                """);
        addClaim(MOTOR_CLAIM, "T-MOTOR", "MOTOR", "IN_REVIEW", "2026-12-20T08:00:00Z");
        jdbc.update("""
                INSERT INTO motor_details (claim_id, vehicle_registration, vehicle_model)
                VALUES (?, 'TEST-1', 'Test model')
                """, MOTOR_CLAIM);
        addClaim(PROPERTY_CLAIM, "T-PROPERTY", "PROPERTY", "WAITING", "2026-12-10T08:00:00Z");
        jdbc.update("""
                INSERT INTO property_details (claim_id, address, damage_type)
                VALUES (?, '1 Test Street', 'Water')
                """, PROPERTY_CLAIM);
    }

    @Test
    void motorClaimMatchesTheContract() throws Exception {
        assertReply("/api/claims/" + MOTOR_CLAIM, """
                {
                  "id": 9001,
                  "version": 3,
                  "claimNumber": "T-MOTOR",
                  "type": "MOTOR",
                  "market": "MARKET_1",
                  "status": "IN_REVIEW",
                  "statusSince": "2026-12-20T08:00:00Z",
                  "dueAt": "2026-12-25T08:00:00Z",
                  "overdue": false,
                  "estimatedCost": { "amount": "2000.00", "currency": "INR" },
                  "paid": { "amount": "750.00", "currency": "INR" },
                  "outstanding": { "amount": "1250.00", "currency": "INR" },
                  "incidentDate": "2026-12-01",
                  "incidentDescription": "Test incident",
                  "claimant": { "name": "Ann Test", "email": "ann@example.com", "phone": "000" },
                  "policy": { "policyNumber": "T-POLICY", "validFrom": "2026-01-01", "validTo": "2026-12-31" },
                  "motorDetails": { "vehicleRegistration": "TEST-1", "vehicleModel": "Test model" },
                  "propertyDetails": null,
                  "allowedMoves": [
                    { "toStatus": "APPROVED", "reasonRequired": false },
                    { "toStatus": "REJECTED", "reasonRequired": true },
                    { "toStatus": "WAITING", "reasonRequired": false }
                  ]
                }
                """);
    }

    @Test
    void propertyClaimMatchesTheContract() throws Exception {
        assertReply("/api/claims/" + PROPERTY_CLAIM, """
                {
                  "id": 9002,
                  "version": 3,
                  "claimNumber": "T-PROPERTY",
                  "type": "PROPERTY",
                  "market": "MARKET_1",
                  "status": "WAITING",
                  "statusSince": "2026-12-10T08:00:00Z",
                  "dueAt": "2026-12-17T08:00:00Z",
                  "overdue": true,
                  "estimatedCost": { "amount": "2000.00", "currency": "INR" },
                  "paid": { "amount": "750.00", "currency": "INR" },
                  "outstanding": { "amount": "1250.00", "currency": "INR" },
                  "incidentDate": "2026-12-01",
                  "incidentDescription": "Test incident",
                  "claimant": { "name": "Ann Test", "email": "ann@example.com", "phone": "000" },
                  "policy": { "policyNumber": "T-POLICY", "validFrom": "2026-01-01", "validTo": "2026-12-31" },
                  "motorDetails": null,
                  "propertyDetails": { "address": "1 Test Street", "damageType": "Water" },
                  "allowedMoves": [{ "toStatus": "IN_REVIEW", "reasonRequired": false }]
                }
                """);
    }

    @Test
    void historyShowsOnlyThisClaimNewestFirst() throws Exception {
        addEvent(9001, MOTOR_CLAIM, "CLAIM_RECEIVED", "2026-12-01T08:00:00Z", "Claim received", null);
        addEvent(9002, MOTOR_CLAIM, "STATUS_CHANGED", "2026-12-20T08:00:00Z", "Moved from Closed to In review",
                "More damage was found.");
        addEvent(9004, MOTOR_CLAIM, "DOCUMENT_ADDED", "2026-12-20T08:00:00Z", "Added at the same moment", null);
        addEvent(9003, PROPERTY_CLAIM, "CLAIM_RECEIVED", "2026-12-05T08:00:00Z", "Claim received", null);

        assertReply("/api/claims/" + MOTOR_CLAIM + "/events", """
                [{
                  "id": 9004, "type": "DOCUMENT_ADDED", "at": "2026-12-20T08:00:00Z",
                  "by": "Test Adjuster", "summary": "Added at the same moment", "reason": null
                }, {
                  "id": 9002, "type": "STATUS_CHANGED", "at": "2026-12-20T08:00:00Z",
                  "by": "Test Adjuster", "summary": "Moved from Closed to In review", "reason": "More damage was found."
                }, {
                  "id": 9001, "type": "CLAIM_RECEIVED", "at": "2026-12-01T08:00:00Z",
                  "by": "Test Adjuster", "summary": "Claim received", "reason": null
                }]
                """);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/claims/999999", "/api/claims/999999/events"})
    void unknownClaimIsNotFound(String url) throws Exception {
        mvc.perform(get(url))
                .andExpect(status().isNotFound())
                .andExpect(content().json("""
                        { "code": "NOT_FOUND", "message": "We could not find this claim.", "fieldErrors": [] }
                        """, JsonCompareMode.STRICT));
    }

    private void addClaim(long id, String claimNumber, String type, String status, String statusSince) {
        jdbc.update("""
                INSERT INTO claim (id, version, claim_number, type, market, status, status_since, received_at,
                                   incident_date, incident_description, estimated_cost, paid, policy_id, claimant_id,
                                   adjuster_id)
                VALUES (?, 3, ?, ?, 'MARKET_1', ?, ?::timestamptz, '2026-12-01T08:00:00Z', '2026-12-01',
                        'Test incident', 2000.00, 750.00, 9000, 9000, 9000)
                """, id, claimNumber, type, status, statusSince);
    }

    private void addEvent(long id, long claimId, String type, String at, String summary, String reason) {
        jdbc.update("""
                INSERT INTO claim_event (id, claim_id, type, occurred_at, actor_name, summary, reason)
                VALUES (?, ?, ?, ?::timestamptz, 'Test Adjuster', ?, ?)
                """, id, claimId, type, at, summary, reason);
    }

    private void assertReply(String url, String expected) throws Exception {
        mvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(content().json(expected, JsonCompareMode.STRICT));
    }
}
