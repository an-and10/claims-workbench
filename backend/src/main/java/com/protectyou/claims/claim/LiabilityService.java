package com.protectyou.claims.claim;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Adds up what we may still have to pay on the current adjuster's whole caseload. */
@Service
class LiabilityService {

    /** All money in the app is INR. The database refuses any other currency. */
    private static final String CURRENCY = "INR";

    private final ClaimRepository claims;
    private final ClaimRules rules;
    private final CurrentAdjuster currentAdjuster;

    LiabilityService(ClaimRepository claims, ClaimRules rules, CurrentAdjuster currentAdjuster) {
        this.claims = claims;
        this.rules = rules;
        this.currentAdjuster = currentAdjuster;
    }

    /** Added up here and not in SQL, so {@link ClaimRules} stays the only place that says what is outstanding. */
    @Transactional(readOnly = true)
    LiabilitySummary summarise() {
        List<Claim> openClaims = claims.findByAdjusterId(currentAdjuster.id()).stream()
                .filter(claim -> rules.isOpen(claim.getStatus()))
                .toList();
        List<Claim> approvedClaims = openClaims.stream()
                .filter(claim -> claim.getStatus() == ClaimStatus.APPROVED)
                .toList();
        return new LiabilitySummary(CURRENCY, totalOutstanding(openClaims), totalOutstanding(approvedClaims),
                openClaims.size());
    }

    private BigDecimal totalOutstanding(List<Claim> claimsToAdd) {
        return claimsToAdd.stream()
                .map(claim -> rules.outstanding(claim.getStatus(), claim.getEstimatedCost(), claim.getPaid()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
