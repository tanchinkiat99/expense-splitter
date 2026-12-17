package com.tanchinkiat.splitter;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExactSplitCalculatorTest {

    @Test void returnsAmountsWhenTheyMatchTotal() {
        List<BigDecimal> amounts = List.of(new BigDecimal("20.00"), new BigDecimal("30.00"), new BigDecimal("50.00"));
        BigDecimal total = new BigDecimal("100.00");

        List<BigDecimal> split = ExactSplitCalculator.split(total, amounts);
        assertEquals(amounts, split);
    }

    @Test void rejectsAmountsThatDoNotMatchTotal() {
        List<BigDecimal> amounts = List.of(new BigDecimal("21.00"), new BigDecimal("30.00"), new BigDecimal("50.00"));
        BigDecimal total = new BigDecimal("100.00");

        assertThrows(IllegalArgumentException.class,
                () -> ExactSplitCalculator.split(total, amounts));
    }

    @Test void rejectsNegativeAmount() {
        List<BigDecimal> amounts = List.of(new BigDecimal("120.00"), new BigDecimal("-20.00"));
        BigDecimal total = new BigDecimal("100.00");

        assertThrows(IllegalArgumentException.class,
                () -> ExactSplitCalculator.split(total, amounts));
    }

    @Test void acceptsTotalWithDifferentScale() {
        List<BigDecimal> amounts = List.of(new BigDecimal("50.00"), new BigDecimal("50.00"));
        BigDecimal total = new BigDecimal("100");

        List<BigDecimal> split = ExactSplitCalculator.split(total, amounts);
        assertEquals(amounts, split);
    }

    @Test void acceptsZeroAmount() {
        List<BigDecimal> amounts = List.of(new BigDecimal("100.00"), new BigDecimal("0.00"));
        BigDecimal total = new BigDecimal("100.00");

        assertEquals(amounts, ExactSplitCalculator.split(total, amounts));
    }
}