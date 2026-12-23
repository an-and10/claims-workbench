package com.protectyou.claims.claim;

import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class CaseloadService {

    private final CaseloadQuery query;
    private final ClaimRules rules;
    private final CurrentAdjuster currentAdjuster;

    CaseloadService(CaseloadQuery query, ClaimRules rules, CurrentAdjuster currentAdjuster) {
        this.query = query;
        this.rules = rules;
        this.currentAdjuster = currentAdjuster;
    }

    @Transactional(readOnly = true)
    CaseloadPage find(CaseloadRequest request) {
        Page<Claim> claims = query.find(currentAdjuster.id(), request);
        return new CaseloadPage(claims.map(this::toItem).getContent(), request.page(), request.size(),
                claims.getTotalElements());
    }

    private CaseloadPage.Item toItem(Claim claim) {
        Instant dueAt = rules.dueAt(claim.getStatus(), claim.getStatusSince());
        return new CaseloadPage.Item(
                claim.getId(),
                claim.getClaimNumber(),
                claim.getType(),
                claim.getMarket(),
                claim.getClaimant().getName(),
                claim.getStatus(),
                claim.getStatusSince(),
                dueAt,
                rules.isOverdue(dueAt),
                new Money(rules.outstanding(claim.getStatus(), claim.getEstimatedCost(), claim.getPaid()),
                        claim.getCurrency()));
    }
}
