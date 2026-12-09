package com.example.account.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountSummaryResponseTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validSummaryHasNoConstraintViolations() {
        AccountSummaryResponse response = new AccountSummaryResponse(
                UUID.randomUUID(),
                "************3456",
                "SAVINGS",
                new BigDecimal("1250.75"));

        assertTrue(validator.validate(response).isEmpty());
    }

    @Test
    void summaryRejectsMissingFieldsAndNegativeBalance() {
        AccountSummaryResponse response =
                new AccountSummaryResponse(null, " ", " ", new BigDecimal("-0.01"));

        assertEquals(4, validator.validate(response).size());
    }
}
