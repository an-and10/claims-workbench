package com.protectyou.claims.claim;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
class Claim {

    @Id
    private Long id;
    private String claimNumber;
    @Enumerated(EnumType.STRING)
    private ClaimType type;
    private String market;
    @Enumerated(EnumType.STRING)
    private ClaimStatus status;
    private Instant statusSince;
    private Instant receivedAt;
    private String currency;
    private BigDecimal estimatedCost;
    private BigDecimal paid;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Claimant claimant;
    private Long adjusterId;

    Long getId() {
        return id;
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

    String getCurrency() {
        return currency;
    }

    BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    BigDecimal getPaid() {
        return paid;
    }

    Claimant getClaimant() {
        return claimant;
    }
}
