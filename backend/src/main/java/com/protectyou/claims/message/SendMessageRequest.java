package com.protectyou.claims.message;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/** The message an adjuster writes. The page makes the request ID, and uses the same one when it tries again. */
record SendMessageRequest(
        @NotNull(message = "Reload the claim and try again.")
        UUID requestId,
        @NotNull(message = "Choose a repairer.")
        Long repairerId,
        @NotBlank(message = "Write a message.")
        @Size(max = 2000, message = "Use 2000 characters or fewer.")
        String text) {
}
