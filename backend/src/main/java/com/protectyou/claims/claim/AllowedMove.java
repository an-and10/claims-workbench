package com.protectyou.claims.claim;

/** A status a claim may move to next. */
record AllowedMove(ClaimStatus toStatus) {

    static AllowedMove to(ClaimStatus status) {
        return new AllowedMove(status);
    }
}
