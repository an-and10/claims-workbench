package com.protectyou.claims.message;

/**
 * The way to reach a repairer. A real one, such as email, would replace {@link SimulatedRepairerSystem}.
 * It would also need its own way to receive replies, because real replies arrive later.
 */
interface RepairerSystem {

    /** Delivers the message and returns the repairer's reply. Throws an exception if it cannot be delivered. */
    String deliver(Message message);
}
