package com.tanchinkiat.splitter;

import com.tanchinkiat.splitter.expense.EqualSplitCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EqualSplitCalculatorTest {

    @Test
    void givesExtraCentToFirstPerson() {
        List<BigDecimal> shares = EqualSplitCalculator.split(new BigDecimal("100.00"), 3);

        List<BigDecimal> expected = List.of(
                new BigDecimal("33.34"),
                new BigDecimal("33.33"),
                new BigDecimal("33.33")
        );
        assertEquals(expected, shares);
    }

    @Test
    void sharesAddUpToTotal() {
        BigDecimal total = new BigDecimal("100.00");
        List<BigDecimal> shares = EqualSplitCalculator.split(total, 7);

        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal share : shares) {
            sum = sum.add(share);
        }

        assertEquals(0, total.compareTo(sum));
    }

    @Test
    void rejectsZeroPeople() {
        assertThrows(IllegalArgumentException.class,
                () -> EqualSplitCalculator.split(new BigDecimal("10.00"), 0));
    }

    @Test
    void rejectsNegativeTotal() {
        assertThrows(IllegalArgumentException.class,
                () -> EqualSplitCalculator.split(new BigDecimal(-1), 1));
    }

    @Test
    void rejectsTotalWithMoreThanTwoDecimals() {
        assertThrows(IllegalArgumentException.class,
                () -> EqualSplitCalculator.split(new BigDecimal("10.005"), 2));
    }
}