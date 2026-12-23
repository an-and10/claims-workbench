package com.protectyou.claims.claim;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
class Claimant {

    @Id
    private Long id;
    private String name;
    private String email;
    private String phone;

    String getName() {
        return name;
    }

    String getEmail() {
        return email;
    }

    String getPhone() {
        return phone;
    }
}
