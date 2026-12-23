package com.protectyou.claims.claim;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** The fields only a motor claim has. */
@Entity
class MotorDetails {

    @Id
    private Long claimId;
    private String vehicleRegistration;
    private String vehicleModel;

    String getVehicleRegistration() {
        return vehicleRegistration;
    }

    String getVehicleModel() {
        return vehicleModel;
    }
}
