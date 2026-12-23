package com.protectyou.claims.claim;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

/** The filters, sorting and paging an adjuster can ask for. All are optional. */
record CaseloadRequest(
        ClaimStatus status,
        ClaimType type,
        @Pattern(regexp = NO_NULL_CHARACTER, message = "Remove the unreadable character.")
        String market,
        @Pattern(regexp = NO_NULL_CHARACTER, message = "Remove the unreadable character.")
        String search,
        @Pattern(regexp = "urgency|newest", message = "Use one of: urgency, newest.")
        String sort,
        @Min(value = 0, message = "The page number starts at 0.")
        @Max(value = 1_000_000, message = "The page number is too high.")
        Integer page,
        @Min(value = 1, message = "Show between 1 and 100 claims on a page.")
        @Max(value = 100, message = "Show between 1 and 100 claims on a page.")
        Integer size) {

    /** PostgreSQL cannot store or compare text that contains this character. */
    private static final String NO_NULL_CHARACTER = "[^\\x00]*";

    CaseloadRequest {
        sort = sort == null || sort.isBlank() ? "urgency" : sort;
        page = page == null ? 0 : page;
        size = size == null ? 20 : size;
    }
}
