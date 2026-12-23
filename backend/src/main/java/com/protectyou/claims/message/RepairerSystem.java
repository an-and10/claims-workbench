package com.protectyou.claims.message;

/** The way to reach a repairer. A real one, such as email, would replace {@link SimulatedRepairerSystem}. */
interface RepairerSystem {

    /** Delivers the message and returns the repairer's reply. Throws an exception if it cannot be delivered. */
    String deliver(Message message);
}
