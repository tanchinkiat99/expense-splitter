package com.tanchinkiat.splitter;

import com.tanchinkiat.splitter.expense.ExactSplitCalculator;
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

    @Test
    void rejectsTotalWithMoreThanTwoDecimals() {
        List<BigDecimal> amounts = List.of(new BigDecimal("20.00"), new BigDecimal("30.00"), new BigDecimal("50.00"));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> ExactSplitCalculator.split(new BigDecimal("100.005"), amounts));
        // The amounts don't match the total either, so check which rule rejected it
        assertEquals("total must have at most 2 decimal places", error.getMessage());
    }

    @Test
    void rejectsAmountWithMoreThanTwoDecimals() {
        // Adds up to a valid total, so only the decimal check can catch it
        List<BigDecimal> amounts = List.of(new BigDecimal("5.005"), new BigDecimal("4.995"));

        assertThrows(IllegalArgumentException.class,
                () -> ExactSplitCalculator.split(new BigDecimal("10.00"), amounts));
    }
}