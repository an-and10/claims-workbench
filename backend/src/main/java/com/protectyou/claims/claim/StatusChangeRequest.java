package com.protectyou.claims.claim;

import jakarta.validation.constraints.NotNull;

/** The move an adjuster asks for. The version is the one of the claim they were looking at. */
record StatusChangeRequest(
        @NotNull(message = "Choose a status.")
        ClaimStatus toStatus,
        String reason,
        @NotNull(message = "Send the version of the claim you were looking at.")
        Long version) {

    /** A blank reason counts as no reason. */
    StatusChangeRequest {
        reason = reason == null || reason.isBlank() ? null : reason.strip();
    }
}
