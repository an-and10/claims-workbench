package com.protectyou.claims.claim;

import java.time.Instant;
import java.util.List;

record CaseloadPage(List<Item> items, int page, int size, long totalItems) {

    record Item(
            long id,
            String claimNumber,
            ClaimType type,
            String market,
            String claimantName,
            ClaimStatus status,
            Instant statusSince,
            Instant dueAt,
            boolean overdue,
            Money outstanding) {
    }
}
