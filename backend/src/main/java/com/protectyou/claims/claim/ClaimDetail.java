package com.protectyou.claims.claim;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** One claim, as the API sends it. Only the details part that matches the claim type is filled. */
record ClaimDetail(
        long id,
        long version,
        String claimNumber,
        ClaimType type,
        String market,
        ClaimStatus status,
        Instant statusSince,
        Instant dueAt,
        boolean overdue,
        Money estimatedCost,
        Money paid,
        Money outstanding,
        LocalDate incidentDate,
        String incidentDescription,
        ClaimantPart claimant,
        PolicyPart policy,
        MotorPart motorDetails,
        PropertyPart propertyDetails,
        List<AllowedMove> allowedMoves) {

    record ClaimantPart(String name, String email, String phone) {
    }

    record PolicyPart(String policyNumber, LocalDate validFrom, LocalDate validTo) {
    }

    record MotorPart(String vehicleRegistration, String vehicleModel) {
    }

    record PropertyPart(String address, String damageType) {
    }
}
