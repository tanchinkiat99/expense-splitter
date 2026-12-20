package com.tanchinkiat.splitter;

import com.tanchinkiat.splitter.balance.BalanceCalculator;
import com.tanchinkiat.splitter.balance.DebtSimplifier;
import com.tanchinkiat.splitter.balance.ExpenseShares;
import com.tanchinkiat.splitter.balance.Transfer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BalanceCalculatorTest {

    private final ExpenseShares dinner = new ExpenseShares("Alice", new BigDecimal("90.00"), Map.of(
            "Alice", new BigDecimal("30.00"),
            "Bob", new BigDecimal("30.00"),
            "Carol", new BigDecimal("30.00")));

    private final ExpenseShares taxi = new ExpenseShares("Bob", new BigDecimal("30.00"), Map.of(
            "Alice", new BigDecimal("10.00"),
            "Bob", new BigDecimal("10.00"),
            "Carol", new BigDecimal("10.00")));

    @Test
    void calculatesNetBalances() {
        Map<String, BigDecimal> expected = Map.of(
                "Alice", new BigDecimal("50.00"),
                "Bob", new BigDecimal("-10.00"),
                "Carol", new BigDecimal("-40.00"));

        assertEquals(expected, BalanceCalculator.calculate(List.of(dinner, taxi)));
    }

    @Test
    void returnsNoBalancesWhenThereAreNoExpenses() {
        assertEquals(Map.of(), BalanceCalculator.calculate(List.of()));
    }

    @Test
    void balancesCanBeSimplified() {
        Map<String, BigDecimal> balances = BalanceCalculator.calculate(List.of(dinner, taxi));

        List<Transfer> expected = List.of(
                new Transfer("Carol", "Alice", new BigDecimal("40.00")),
                new Transfer("Bob", "Alice", new BigDecimal("10.00")));

        assertEquals(expected, DebtSimplifier.simplify(balances));
    }
}
