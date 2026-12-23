package com.protectyou.claims.claim;

import jakarta.validation.constraints.NotNull;

/** The move an adjuster asks for. The version is the one of the claim they were looking at. A reason is optional. */
record StatusChangeRequest(
        @NotNull(message = "Choose a status.")
        ClaimStatus toStatus,
        String reason,
        @NotNull(message = "Reload the claim and try again.")
        Long version) {

    /** A blank reason counts as no reason. */
    StatusChangeRequest {
        reason = reason == null || reason.isBlank() ? null : reason.strip();
    }
}
