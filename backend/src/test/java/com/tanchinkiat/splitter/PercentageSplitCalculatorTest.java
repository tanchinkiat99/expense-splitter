package com.tanchinkiat.splitter;

import com.tanchinkiat.splitter.expense.PercentageSplitCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PercentageSplitCalculatorTest {

    @Test
    void givesExtraCentToFirstPerson() {
        List<BigDecimal> percentages = List.of(
                new BigDecimal("33.33"), new BigDecimal("33.33"), new BigDecimal("33.34"));

        List<BigDecimal> shares = PercentageSplitCalculator.split(new BigDecimal("10.00"), percentages);

        List<BigDecimal> expected = List.of(
                new BigDecimal("3.34"), new BigDecimal("3.33"), new BigDecimal("3.33"));
        assertEquals(expected, shares);
    }

    @Test
    void doesNotGiveExtraCentToPersonOnZeroPercent() {
        List<BigDecimal> percentages = List.of(
                new BigDecimal("0"), new BigDecimal("50"), new BigDecimal("50"));

        List<BigDecimal> shares = PercentageSplitCalculator.split(new BigDecimal("10.01"), percentages);

        List<BigDecimal> expected = List.of(
                new BigDecimal("0.00"), new BigDecimal("5.01"), new BigDecimal("5.00"));
        assertEquals(expected, shares);
    }

    @Test
    void sharesAddUpToTotal() {
        BigDecimal total = new BigDecimal("99.99");
        List<BigDecimal> percentages = List.of(
                new BigDecimal("12.5"), new BigDecimal("37.5"), new BigDecimal("16.67"), new BigDecimal("33.33"));

        List<BigDecimal> shares = PercentageSplitCalculator.split(total, percentages);

        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal share : shares) {
            sum = sum.add(share);
        }
        assertEquals(0, total.compareTo(sum));
    }

    @Test
    void rejectsPercentagesThatDoNotAddUpToHundred() {
        List<BigDecimal> percentages = List.of(new BigDecimal("50"), new BigDecimal("40"));

        assertThrows(IllegalArgumentException.class,
                () -> PercentageSplitCalculator.split(new BigDecimal("100.00"), percentages));
    }

    @Test
    void rejectsNegativePercentage() {
        // Adds up to 100, so only the negative check can catch it
        List<BigDecimal> percentages = List.of(new BigDecimal("120"), new BigDecimal("-20"));

        assertThrows(IllegalArgumentException.class,
                () -> PercentageSplitCalculator.split(new BigDecimal("100.00"), percentages));
    }

    @Test
    void rejectsTotalWithMoreThanTwoDecimals() {
        List<BigDecimal> percentages = List.of(
                new BigDecimal("33.33"), new BigDecimal("33.33"), new BigDecimal("33.34"));

        assertThrows(IllegalArgumentException.class,
                () -> PercentageSplitCalculator.split(new BigDecimal("10.005"), percentages));
    }
}
