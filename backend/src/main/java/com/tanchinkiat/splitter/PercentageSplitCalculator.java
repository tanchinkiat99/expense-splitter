package com.tanchinkiat.splitter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class PercentageSplitCalculator {

    public static List<BigDecimal> split(BigDecimal total, List<BigDecimal> percentages) {
        // 1. Validate: total is positive, list isn't empty,
        //    no negative percentages, percentages add up to 100
        if (total.signum() < 1) {
            throw new IllegalArgumentException("total must be positive");
        }

        if (percentages == null || percentages.isEmpty()) {
            throw new IllegalArgumentException("percentages cannot be empty");
        }

        BigDecimal percentageSum = BigDecimal.ZERO;
        for (BigDecimal percentage : percentages) {
            if (percentage.signum() < 0) {
                throw new IllegalArgumentException("percentages cannot be negative");
            }
            percentageSum = percentageSum.add(percentage);
        }

        if (percentageSum.compareTo(BigDecimal.valueOf(100)) != 0) {
            throw new IllegalArgumentException("percentages must add up to 100");
        }

        // 2. Work out each share, rounded down, and keep a running sum
        List<BigDecimal> amounts = new ArrayList<>();
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal percentage : percentages) {
            BigDecimal amount = total.multiply(percentage).divide(
                    BigDecimal.valueOf(100),
                    2,
                    RoundingMode.DOWN
            );
            sum = sum.add(amount);
            amounts.add(amount);
        }

        // 3. Find the leftover cents: total minus sum
        BigDecimal leftover = total.subtract(sum);

        // 4. Give one extra cent each to the first people, skipping anyone on 0%
        for (int i = 0; i < percentages.size(); i++) {
            if (leftover.compareTo(BigDecimal.ZERO) == 0) {
                break;
            }
            if (percentages.get(i).compareTo(BigDecimal.ZERO) > 0) {
                amounts.set(i, amounts.get(i).add(BigDecimal.valueOf(0.01)));
                leftover = leftover.subtract(BigDecimal.valueOf(0.01));
            }
        }
        return amounts;
    }
}
