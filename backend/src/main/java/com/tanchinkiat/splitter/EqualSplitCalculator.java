package com.tanchinkiat.splitter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class EqualSplitCalculator {

    public static List<BigDecimal> split(BigDecimal total, int people) {
        // Input validation

        if (people < 1) {
            throw new IllegalArgumentException("people must be at least 1");
        }
        if (total.signum() != 1) {
            throw new IllegalArgumentException("total must be positive");
        }

        BigDecimal count = BigDecimal.valueOf(people);

        // Rounded DOWN to 2 decimals, so we never hand out too much
        BigDecimal base = total.divide(count, 2, RoundingMode.DOWN);

        // Get remainder
        BigDecimal remainder = total.subtract(count.multiply(base));

        // Converts 0.01 to 1, 0.04 to 4
        int extraCents = remainder.movePointRight(2).intValueExact();

        List<BigDecimal> shares = new ArrayList<>();
        for (int i = 0; i < people; i++) {
            if (extraCents > 0) {
                shares.add(base.add(BigDecimal.valueOf(0.01)));
                extraCents--;
            } else {
                shares.add(base);
            }
        }
        return shares;
    }
}