package com.protectyou.claims.claim;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** The fields only a property claim has. */
@Entity
class PropertyDetails {

    @Id
    private Long claimId;
    private String address;
    private String damageType;

    String getAddress() {
        return address;
    }

    String getDamageType() {
        return damageType;
    }
}
