package com.protectyou.claims.claim;

enum ClaimStatus {
    NEW("New"),
    IN_REVIEW("In review"),
    WAITING("Waiting"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    CLOSED("Closed");

    private final String label;

    ClaimStatus(String label) {
        this.label = label;
    }

    /** The name an adjuster sees, in the history and in messages. */
    String label() {
        return label;
    }
}
