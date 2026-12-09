package com.example.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountSummaryResponse(
        @NotNull
        UUID accountId,
        @NotBlank
        String maskedAccountNumber,
        @NotBlank
        String accountType,
        @NotNull
        @PositiveOrZero
        BigDecimal availableBalance) {
}
