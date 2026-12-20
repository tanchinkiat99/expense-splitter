package com.tanchinkiat.splitter.balance;

import java.math.BigDecimal;
import java.util.Map;

public record ExpenseShares(String paidBy, BigDecimal amount, Map<String, BigDecimal> shares) {
}