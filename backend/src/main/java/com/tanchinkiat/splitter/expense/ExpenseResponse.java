package com.tanchinkiat.splitter.expense;

import java.math.BigDecimal;
import java.util.List;

public record ExpenseResponse(Long id, String description, BigDecimal amount, String currencyCode,
                              String paidBy, List<ShareResponse> shares, BigDecimal baseAmount) {

    public static ExpenseResponse from(Expense expense) {
        List<ShareResponse> shares = expense.getShares().entrySet().stream()
                .map(entry -> new ShareResponse(entry.getKey().getUsername(), entry.getValue()))
                .toList();
        return new ExpenseResponse(expense.getId(), expense.getDescription(), expense.getOriginalAmount(),
                expense.getCurrencyCode(), expense.getPaidBy().getUsername(), shares, expense.getBaseAmount());
    }
}