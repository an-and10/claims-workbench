package com.protectyou.claims.claim;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
class Claim {

    @Id
    private Long id;
    /** Goes up by itself with every change. A change based on an older version is refused. */
    @Version
    private long version;
    private String claimNumber;
    @Enumerated(EnumType.STRING)
    private ClaimType type;
    private String market;
    @Enumerated(EnumType.STRING)
    private ClaimStatus status;
    private Instant statusSince;
    private Instant receivedAt;
    private LocalDate incidentDate;
    private String incidentDescription;
    private String currency;
    private BigDecimal estimatedCost;
    private BigDecimal paid;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Policy policy;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Claimant claimant;
    private Long adjusterId;

    void moveTo(ClaimStatus newStatus, Instant at) {
        status = newStatus;
        statusSince = at;
    }

    Long getId() {
        return id;
    }

    long getVersion() {
        return version;
    }

    String getClaimNumber() {
        return claimNumber;
    }

    ClaimType getType() {
        return type;
    }

    String getMarket() {
        return market;
    }

    ClaimStatus getStatus() {
        return status;
    }

    Instant getStatusSince() {
        return statusSince;
    }

    LocalDate getIncidentDate() {
        return incidentDate;
    }

    String getIncidentDescription() {
        return incidentDescription;
    }

    String getCurrency() {
        return currency;
    }

    BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    BigDecimal getPaid() {
        return paid;
    }

    Policy getPolicy() {
        return policy;
    }

    Claimant getClaimant() {
        return claimant;
    }
}
