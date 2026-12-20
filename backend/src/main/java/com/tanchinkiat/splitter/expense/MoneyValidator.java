package com.tanchinkiat.splitter.expense;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class MoneyValidator {

    private MoneyValidator() {
    }

    static void validateTotal(BigDecimal total) {
        // throw if total is null
        if (total == null) {
            throw new IllegalArgumentException("total must not be null");
        }

        // throw if total is zero or negative
        if (total.signum() < 1) {
            throw new IllegalArgumentException("total must be positive");
        }

        // throw if total has fractions of a cent
        if (!hasAtMostTwoDecimals(total)) {
            throw new IllegalArgumentException("total must have at most 2 decimal places");
        }
    }

    // True if rounding to 2 dp doesn't change the value, so 10.000 is fine but 10.005 isn't
    static boolean hasAtMostTwoDecimals(BigDecimal value) {
        return value.compareTo(value.setScale(2, RoundingMode.DOWN)) == 0;
    }
}