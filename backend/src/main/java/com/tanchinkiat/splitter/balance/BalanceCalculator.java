package com.tanchinkiat.splitter.balance;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BalanceCalculator {

    public static Map<String, BigDecimal> calculate(List<ExpenseShares> expenses) {
        Map<String, BigDecimal> balances = new HashMap<>();
        for (ExpenseShares expense : expenses) {
            // add the full amount to the payer's balance
            balances.merge(expense.paidBy(), expense.amount(), BigDecimal::add);

            // subtract each person's share from their balance
            for (Map.Entry<String, BigDecimal> entry : expense.shares().entrySet()) {
                String person = entry.getKey();
                BigDecimal share = entry.getValue();
                balances.merge(person, share.negate(), BigDecimal::add);
            }
        }
        return balances;
    }
}