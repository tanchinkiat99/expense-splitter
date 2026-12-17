package com.tanchinkiat.splitter;

import java.math.BigDecimal;
import java.util.List;

public class ExactSplitCalculator {

    public static List<BigDecimal> split(BigDecimal total, List<BigDecimal> amounts) {
        // throw if total is zero or negative
        if (total.compareTo(BigDecimal.ZERO) < 1) {
            throw new IllegalArgumentException("total must be positive");
        }
        // throw if amounts is empty
        if (amounts == null || amounts.isEmpty()) {
            throw new IllegalArgumentException("amounts cannot be empty");
        }
        // throw if any amount is negative (zero is allowed)
        for (BigDecimal amount : amounts) {
            if (amount.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("amounts cannot be negative");
            }
        }
        // throw if the amounts don't add up to total
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal amount : amounts) {
            sum = sum.add(amount);
        }
        if (sum.compareTo(total) != 0) {
            throw new IllegalArgumentException("amounts must add up to total");
        }

        return List.copyOf(amounts);
    }
}