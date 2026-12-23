package com.protectyou.claims.claim;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
class Adjuster {

    @Id
    private Long id;
    private String name;

    String getName() {
        return name;
    }
}
