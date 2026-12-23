package com.protectyou.claims.message;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

/** A partner business, such as a garage or a builder. */
@Entity
class Repairer {

    @Id
    private Long id;
    private String name;
    @Enumerated(EnumType.STRING)
    private Trade trade;

    Long getId() {
        return id;
    }

    String getName() {
        return name;
    }

    Trade getTrade() {
        return trade;
    }
}
