package com.protectyou.claims.claim;

/** A status a claim may move to next, and whether the adjuster must give a reason. */
record AllowedMove(ClaimStatus toStatus, boolean reasonRequired) {

    static AllowedMove to(ClaimStatus status) {
        return new AllowedMove(status, false);
    }

    static AllowedMove withReasonTo(ClaimStatus status) {
        return new AllowedMove(status, true);
    }
}
