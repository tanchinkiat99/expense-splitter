package com.tanchinkiat.splitter.expense;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class ConvertedSplitCalculator {

    // Converts each amount, making sure the results add up to baseTotal
    public static List<BigDecimal> split(BigDecimal baseTotal, List<BigDecimal> amounts, BigDecimal rate) {
        // multiply each amount by the rate, rounded DOWN to 2 decimals
        List<BigDecimal> convertedAmounts = new ArrayList<>(amounts
                .stream()
                .map(a -> a.multiply(rate).setScale(2, RoundingMode.DOWN))
                .toList());

        // work out how many cents are left over
        BigDecimal convertedTotal = BigDecimal.ZERO;
        for (BigDecimal convertedAmount : convertedAmounts) {
            convertedTotal = convertedTotal.add(convertedAmount);
        }
        BigDecimal leftover = baseTotal.subtract(convertedTotal);

        // give one cent each to the first people, skipping anyone whose amount is 0
        for (int i = 0; i < amounts.size() && leftover.signum() > 0; i++) {
            if (amounts.get(i).compareTo(BigDecimal.ZERO) > 0) {
                convertedAmounts.set(i, convertedAmounts.get(i).add(BigDecimal.valueOf(0.01)));
                leftover = leftover.subtract(BigDecimal.valueOf(0.01));
            }
        }
        return convertedAmounts;
    }
}