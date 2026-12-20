package com.tanchinkiat.splitter;

import com.tanchinkiat.splitter.balance.DebtSimplifier;
import com.tanchinkiat.splitter.balance.Transfer;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DebtSimplifierTest {

    @Test
    void matchesLargestDebtorWithLargestCreditor() {
        Map<String, BigDecimal> nets = Map.of(
                "Alice", new BigDecimal("50.00"),
                "Bob", new BigDecimal("10.00"),
                "Carol", new BigDecimal("-40.00"),
                "Dave", new BigDecimal("-20.00"));

        List<Transfer> expected = List.of(
                new Transfer("Carol", "Alice", new BigDecimal("40.00")),
                new Transfer("Dave", "Alice", new BigDecimal("10.00")),
                new Transfer("Dave", "Bob", new BigDecimal("10.00")));

        assertEquals(expected, DebtSimplifier.simplify(nets));
    }

    @Test
    void rejectsNetsThatDoNotAddUpToZero() {
        Map<String, BigDecimal> nets = Map.of(
                "Alice", new BigDecimal("50.00"),
                "Bob", new BigDecimal("-40.00"));

        assertThrows(IllegalArgumentException.class,
                () -> DebtSimplifier.simplify(nets));
    }

    @Test
    void returnsNoTransfersWhenEveryoneIsSettled() {
        Map<String, BigDecimal> nets = Map.of(
                "Alice", new BigDecimal("0.00"),
                "Bob", new BigDecimal("0.00"));

        assertEquals(List.of(), DebtSimplifier.simplify(nets));
    }
}
