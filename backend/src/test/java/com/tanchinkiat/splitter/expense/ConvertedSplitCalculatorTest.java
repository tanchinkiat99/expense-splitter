package com.tanchinkiat.splitter.expense;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConvertedSplitCalculatorTest {

    private static final BigDecimal YEN_TO_SGD = new BigDecimal("0.0088");

    @Test
    void convertsEachAmount() {
        List<BigDecimal> yen = List.of(new BigDecimal("700"), new BigDecimal("300"));

        List<BigDecimal> shares = ConvertedSplitCalculator.split(new BigDecimal("8.80"), yen, YEN_TO_SGD);

        assertEquals(List.of(new BigDecimal("6.16"), new BigDecimal("2.64")), shares);
    }

    @Test
    void givesLeftoverCentToFirstPerson() {
        // Each converts to 2.93 after rounding down, which only adds up to 8.79
        List<BigDecimal> yen = List.of(new BigDecimal("334"), new BigDecimal("333"), new BigDecimal("333"));

        List<BigDecimal> shares = ConvertedSplitCalculator.split(new BigDecimal("8.80"), yen, YEN_TO_SGD);

        assertEquals(List.of(new BigDecimal("2.94"), new BigDecimal("2.93"), new BigDecimal("2.93")), shares);
    }

    @Test
    void doesNotGiveLeftoverCentToPersonWhoOwesNothing() {
        List<BigDecimal> yen = List.of(new BigDecimal("0"), new BigDecimal("500"), new BigDecimal("500"));

        List<BigDecimal> shares = ConvertedSplitCalculator.split(
                new BigDecimal("3.33"), yen, new BigDecimal("0.00333"));

        assertEquals(List.of(new BigDecimal("0.00"), new BigDecimal("1.67"), new BigDecimal("1.66")), shares);
    }

    @Test
    void givesLeftoverCentToPersonWhoseShareRoundsDownToZero() {
        // ¥1 each is 0.0088 SGD, which rounds down to 0.00, but together the ¥2 bill is 0.02
        List<BigDecimal> yen = List.of(new BigDecimal("1"), new BigDecimal("1"));

        List<BigDecimal> shares = ConvertedSplitCalculator.split(new BigDecimal("0.02"), yen, YEN_TO_SGD);

        assertEquals(List.of(new BigDecimal("0.01"), new BigDecimal("0.01")), shares);
    }

    @Test
    void leavesAmountsUnchangedWhenRateIsOne() {
        List<BigDecimal> sgd = List.of(new BigDecimal("70.50"), new BigDecimal("29.50"));

        List<BigDecimal> shares = ConvertedSplitCalculator.split(new BigDecimal("100.00"), sgd, BigDecimal.ONE);

        assertEquals(sgd, shares);
    }
}
