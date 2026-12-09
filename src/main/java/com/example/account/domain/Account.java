package com.example.account.domain;

import java.math.BigDecimal;
import java.util.UUID;

public record Account(
        UUID id,
        String accountNumber,
        String accountType,
        BigDecimal availableBalance) {
}
