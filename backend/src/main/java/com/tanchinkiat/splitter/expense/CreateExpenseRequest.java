package com.tanchinkiat.splitter.expense;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record CreateExpenseRequest(
        @NotBlank @Size(max = 255) String description,
        @NotNull @Positive @Digits(
                integer = 10,
                fraction = 2,
                message = "must have at most 2 decimal places"
        ) BigDecimal amount,
        @NotNull @Pattern(regexp = "[A-Z]{3}", message = "must be a 3-letter code like SGD") String currencyCode,
        @NotBlank String paidBy,
        @NotEmpty List<@NotBlank String> participants
        ) {
}