package com.protectyou.claims.message;

import org.springframework.stereotype.Component;

/** Stands in for real repairers: replies at once, except for the one sample repairer that always fails. */
@Component
class SimulatedRepairerSystem implements RepairerSystem {

    /** The name in the sample data. */
    private static final String ALWAYS_FAILS = "Always Fails Garage";

    @Override
    public String deliver(Message message) {
        if (message.getRepairer().getName().equals(ALWAYS_FAILS)) {
            throw new IllegalStateException("This simulated repairer always fails.");
        }
        return "Thank you for your message. We will look into it and come back to you.";
    }
}
