package com.protectyou.claims.claim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Runs on the test database. Each test is rolled back, so nothing it adds is kept. */
@SpringBootTest
@Transactional
class ClaimTablesTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void sampleClaimsCoverEveryTypeStatusAndMarket() {
        assertThat(count("SELECT count(*) FROM claim")).isEqualTo(30);
        assertThat(count("SELECT count(DISTINCT type) FROM claim")).isEqualTo(2);
        assertThat(count("SELECT count(DISTINCT status) FROM claim")).isEqualTo(6);
        assertThat(count("SELECT count(DISTINCT market) FROM claim")).isEqualTo(6);
    }

    @Test
    void everySampleClaimHasExactlyOneDetailsPart() {
        int claimsWithoutExactlyOne = count("""
                SELECT count(*)
                FROM claim
                LEFT JOIN motor_details motor ON motor.claim_id = claim.id
                LEFT JOIN property_details property ON property.claim_id = claim.id
                WHERE num_nonnulls(motor.claim_id, property.claim_id) <> 1
                """);

        assertThat(claimsWithoutExactlyOne).isZero();
    }

    @Test
    void sampleHistoryFollowsTheAllowedMovesAndEndsInTheClaimStatus() {
        Set<String> movesWithoutReason = Set.of("NEW to IN_REVIEW", "IN_REVIEW to WAITING", "WAITING to IN_REVIEW",
                "IN_REVIEW to APPROVED", "APPROVED to CLOSED", "REJECTED to CLOSED");
        Set<String> movesWithReason = Set.of("IN_REVIEW to REJECTED", "CLOSED to IN_REVIEW");

        for (Map<String, Object> claim : jdbc.queryForList("SELECT * FROM claim")) {
            List<Map<String, Object>> events = jdbc.queryForList(
                    "SELECT * FROM claim_event WHERE claim_id = ? ORDER BY occurred_at", claim.get("id"));
            assertThat(events.getFirst().get("type")).isEqualTo("CLAIM_RECEIVED");

            String status = "NEW";
            for (Map<String, Object> event : events.subList(1, events.size())) {
                // "Moved from In review to Waiting" becomes "IN_REVIEW to WAITING".
                String move = event.get("summary").toString().replace("Moved from ", "")
                        .toUpperCase().replace(" TO ", " to ").replace("IN REVIEW", "IN_REVIEW");
                assertThat(move).as("%s", claim.get("claim_number")).startsWith(status + " to ");
                assertThat(event.get("reason") == null ? movesWithoutReason : movesWithReason).contains(move);
                status = move.substring(move.indexOf(" to ") + 4);
            }
            assertThat(claim.get("status")).isEqualTo(status);
            assertThat(claim.get("status_since")).isEqualTo(events.getLast().get("occurred_at"));
        }
    }

    @Test
    void sampleDatesAreInThePastAndInsideThePolicyPeriod() {
        assertThat(count("SELECT count(*) FROM claim_event WHERE occurred_at > now()")).isZero();
        assertThat(count("""
                SELECT count(*)
                FROM claim
                JOIN policy ON policy.id = claim.policy_id
                WHERE incident_date NOT BETWEEN valid_from AND valid_to
                   OR incident_date > (received_at AT TIME ZONE 'UTC')::date
                """)).isZero();
    }

    @Test
    void acceptsDetailsThatMatchTheClaimType() {
        addMotorDetails(addClaim("TEST-1", "MOTOR"));
        addPropertyDetails(addClaim("TEST-2", "PROPERTY"));
    }

    @Test
    void refusesMotorDetailsOnAPropertyClaim() {
        long claimId = addClaim("TEST-1", "PROPERTY");

        assertThatThrownBy(() -> addMotorDetails(claimId))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("motor_details_match_claim");
    }

    @Test
    void refusesPropertyDetailsOnAMotorClaim() {
        long claimId = addClaim("TEST-1", "MOTOR");

        assertThatThrownBy(() -> addPropertyDetails(claimId))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("property_details_match_claim");
    }

    @Test
    void refusesMotorDetailsLabelledAsProperty() {
        long claimId = addClaim("TEST-1", "PROPERTY");

        assertRefused("INSERT INTO motor_details (claim_id, claim_type, vehicle_registration, vehicle_model) "
                + "VALUES (" + claimId + ", 'PROPERTY', 'TEST', 'Test')", "motor_details_type");
    }

    @Test
    void refusesPropertyDetailsLabelledAsMotor() {
        long claimId = addClaim("TEST-1", "MOTOR");

        assertRefused("INSERT INTO property_details (claim_id, claim_type, address, damage_type) "
                + "VALUES (" + claimId + ", 'MOTOR', 'Test', 'Test')", "property_details_type");
    }

    @Test
    void refusesToChangeTheTypeOfAClaimThatHasDetails() {
        long claimId = addClaim("TEST-1", "MOTOR");
        addMotorDetails(claimId);

        assertThatThrownBy(() -> jdbc.update("UPDATE claim SET type = 'PROPERTY' WHERE id = ?", claimId))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("motor_details_match_claim");
    }

    @Test
    void refusesADuplicateClaimNumber() {
        addClaim("TEST-1", "MOTOR");

        assertThatThrownBy(() -> addClaim("TEST-1", "MOTOR"))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("claim_number_unique");
    }

    @Test
    void refusesADuplicatePolicyNumber() {
        assertRefused("INSERT INTO policy (policy_number, valid_from, valid_to) "
                + "SELECT policy_number, valid_from, valid_to FROM policy LIMIT 1", "policy_number_unique");
    }

    @Test
    void refusesANegativeEstimate() {
        assertRefused("UPDATE claim SET estimated_cost = -0.01", "claim_amounts_not_negative");
    }

    @Test
    void refusesANegativePaidAmount() {
        assertRefused("UPDATE claim SET paid = -0.01", "claim_amounts_not_negative");
    }

    @Test
    void savesAClaimWithoutACurrencyAsInr() {
        long claimId = addClaim("TEST-1", "MOTOR");

        assertThat(jdbc.queryForObject("SELECT currency FROM claim WHERE id = ?", String.class, claimId))
                .isEqualTo("INR");
    }

    @Test
    void refusesAnotherCurrency() {
        assertRefused("UPDATE claim SET currency = 'USD'", "claim_currency_inr");
    }

    @Test
    void refusesAnUnknownStatus() {
        assertRefused("UPDATE claim SET status = 'OPEN'", "claim_status_known");
    }

    @Test
    void refusesAnUnknownClaimType() {
        assertThatThrownBy(() -> addClaim("TEST-1", "TRAVEL"))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("claim_type_known");
    }

    private void assertRefused(String sql, String constraint) {
        assertThatThrownBy(() -> jdbc.update(sql))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining(constraint);
    }

    private int count(String sql) {
        return jdbc.queryForObject(sql, Integer.class);
    }

    private long addClaim(String claimNumber, String type) {
        return jdbc.queryForObject("""
                INSERT INTO claim (claim_number, type, market, status, status_since, received_at, incident_date,
                                   incident_description, estimated_cost, policy_id, claimant_id, adjuster_id)
                SELECT ?, ?, 'MARKET_1', 'NEW', now(), now(), current_date, 'Test incident', 100.00,
                       (SELECT min(id) FROM policy), (SELECT min(id) FROM claimant), (SELECT min(id) FROM adjuster)
                RETURNING id
                """, Long.class, claimNumber, type);
    }

    private void addMotorDetails(long claimId) {
        jdbc.update("INSERT INTO motor_details (claim_id, vehicle_registration, vehicle_model) VALUES (?, 'TEST', 'Test')",
                claimId);
    }

    private void addPropertyDetails(long claimId) {
        jdbc.update("INSERT INTO property_details (claim_id, address, damage_type) VALUES (?, 'Test', 'Test')", claimId);
    }
}
