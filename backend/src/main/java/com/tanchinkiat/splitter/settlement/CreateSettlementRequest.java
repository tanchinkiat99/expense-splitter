package com.tanchinkiat.splitter.settlement;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateSettlementRequest(
        @NotBlank String from,
        @NotBlank String to,
        @NotNull @Positive @Digits(
                integer = 10,
                fraction = 2,
                message = "must have at most 2 decimal places"
        ) BigDecimal amount
) {
}