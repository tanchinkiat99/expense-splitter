package com.tanchinkiat.splitter.expense;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record ParticipantRequest(@NotBlank String username, BigDecimal value) {
}
