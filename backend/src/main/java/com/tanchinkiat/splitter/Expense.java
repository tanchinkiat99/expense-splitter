package com.tanchinkiat.splitter;

import java.math.BigDecimal;
import java.util.Map;

public record Expense(String paidBy, BigDecimal amount, Map<String, BigDecimal> shares) {
}