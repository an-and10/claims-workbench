package com.protectyou.claims.claim;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;

/** One line of a claim's history. */
@Entity
class ClaimEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long claimId;
    @Enumerated(EnumType.STRING)
    private ClaimEventType type;
    private Instant occurredAt;
    private String actorName;
    private String summary;
    private String reason;

    /** Needed by JPA. */
    protected ClaimEvent() {
    }

    ClaimEvent(Long claimId, ClaimEventType type, Instant occurredAt, String actorName, String summary,
            String reason) {
        this.claimId = claimId;
        this.type = type;
        this.occurredAt = occurredAt;
        this.actorName = actorName;
        this.summary = summary;
        this.reason = reason;
    }

    Long getId() {
        return id;
    }

    ClaimEventType getType() {
        return type;
    }

    Instant getOccurredAt() {
        return occurredAt;
    }

    String getActorName() {
        return actorName;
    }

    String getSummary() {
        return summary;
    }

    String getReason() {
        return reason;
    }
}
