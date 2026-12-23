package com.protectyou.claims.claim;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** The approved part is included in outstanding. Amounts are sent as strings with two decimals, as in {@link Money}. */
record LiabilitySummary(
        String currency,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal outstanding,
        @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal approvedPart,
        int openClaims) {

    LiabilitySummary {
        outstanding = outstanding.setScale(2, RoundingMode.UNNECESSARY);
        approvedPart = approvedPart.setScale(2, RoundingMode.UNNECESSARY);
    }
}
