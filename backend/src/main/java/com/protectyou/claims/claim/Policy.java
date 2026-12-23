package com.protectyou.claims.claim;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
class Policy {

    @Id
    private Long id;
    private String policyNumber;
    private LocalDate validFrom;
    private LocalDate validTo;

    String getPolicyNumber() {
        return policyNumber;
    }

    LocalDate getValidFrom() {
        return validFrom;
    }

    LocalDate getValidTo() {
        return validTo;
    }
}
