package com.protectyou.claims.claim;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
class ClaimRules {

    private final ClaimSettings settings;
    private final Clock clock;

    ClaimRules(ClaimSettings settings, Clock clock) {
        this.settings = settings;
        this.clock = clock;
    }

    /** When the time limit for the status runs out, or null if the status has no limit. */
    Instant dueAt(ClaimStatus status, Instant statusSince) {
        Duration limit = settings.timeLimits().get(status);
        return limit == null ? null : statusSince.plus(limit);
    }

    boolean isOverdue(Instant dueAt) {
        return dueAt != null && clock.instant().isAfter(dueAt);
    }

    /** What we may still have to pay: never below zero, and nothing for rejected or closed claims. */
    BigDecimal outstanding(ClaimStatus status, BigDecimal estimatedCost, BigDecimal paid) {
        return switch (status) {
            case NEW, IN_REVIEW, WAITING, APPROVED -> estimatedCost.subtract(paid).max(BigDecimal.ZERO);
            case REJECTED, CLOSED -> BigDecimal.ZERO;
        };
    }
}
