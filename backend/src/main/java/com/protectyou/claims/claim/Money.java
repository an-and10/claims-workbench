package com.protectyou.claims.claim;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** The amount is sent as a string with two decimals, so no precision is lost. */
record Money(@JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal amount, String currency) {

    Money {
        amount = amount.setScale(2, RoundingMode.UNNECESSARY);
    }
}
