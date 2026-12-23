package com.protectyou.claims.claim;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ClaimRulesTest {

    private static final Instant NOW = Instant.parse("2026-12-24T09:30:00Z");

    private final ClaimRules rules = new ClaimRules(
            new ClaimSettings(Map.of(ClaimStatus.WAITING, Duration.ofDays(7)), 1),
            Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void isDueWhenTheTimeLimitOfTheStatusRunsOut() {
        assertThat(rules.dueAt(ClaimStatus.WAITING, Instant.parse("2026-12-10T08:00:00Z")))
                .isEqualTo("2026-12-17T08:00:00Z");
    }

    @Test
    void closedClaimIsNeverDueOrOverdue() {
        Instant dueAt = rules.dueAt(ClaimStatus.CLOSED, Instant.parse("2020-01-01T00:00:00Z"));

        assertThat(dueAt).isNull();
        assertThat(rules.isOverdue(dueAt)).isFalse();
    }

    @Test
    void isOverdueOnlyAfterTheDueMoment() {
        assertThat(rules.isOverdue(NOW.minusSeconds(1))).isTrue();
        assertThat(rules.isOverdue(NOW)).isFalse();
        assertThat(rules.isOverdue(NOW.plusSeconds(1))).isFalse();
    }

    @ParameterizedTest
    @CsvSource({
            "NEW,       2000.00,    0.00, 2000.00",
            "IN_REVIEW, 2000.00,  750.00, 1250.00",
            "WAITING,   2000.00, 2000.00,    0.00",
            "APPROVED,  2000.00, 2500.00,    0.00",
            "REJECTED,  2000.00,    0.00,    0.00",
            "CLOSED,    2000.00,  750.00,    0.00"
    })
    void outstandingIsWhatWeMayStillHaveToPay(
            ClaimStatus status, BigDecimal estimatedCost, BigDecimal paid, BigDecimal expected) {
        assertThat(rules.outstanding(status, estimatedCost, paid)).isEqualByComparingTo(expected);
    }
}
