package com.tanchinkiat.splitter.expense;

import java.math.BigDecimal;
import java.util.List;

public class ExactSplitCalculator {

    public static List<BigDecimal> split(BigDecimal total, List<BigDecimal> amounts) {
        // throw if total is not a valid money amount
        MoneyValidator.validateTotal(total);

        // throw if amounts is empty
        if (amounts == null || amounts.isEmpty()) {
            throw new IllegalArgumentException("amounts cannot be empty");
        }
        // throw if any amount is negative (zero is allowed) or has fractions of a cent
        for (BigDecimal amount : amounts) {
            if (amount.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("amounts cannot be negative");
            }
            if (!MoneyValidator.hasAtMostTwoDecimals(amount)) {
                throw new IllegalArgumentException("amounts must have at most 2 decimal places");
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