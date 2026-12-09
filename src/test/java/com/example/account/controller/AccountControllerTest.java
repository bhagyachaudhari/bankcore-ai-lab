package com.example.account.controller;

import com.example.account.dto.AccountSummaryResponse;
import com.example.account.exception.AccountNotFoundException;
import com.example.account.service.AccountService;
import com.example.customer.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
@Import(GlobalExceptionHandler.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @Test
    void getAccountSummaryReturnsSummaryWhenAccountExists() throws Exception {
        UUID accountId = UUID.randomUUID();
        when(accountService.getAccountSummary(accountId))
                .thenReturn(new AccountSummaryResponse(
                        accountId,
                        "************3456",
                        "SAVINGS",
                        new BigDecimal("1250.75")));

        mockMvc.perform(get("/api/accounts/{accountId}/summary", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value(accountId.toString()))
                .andExpect(jsonPath("$.maskedAccountNumber").value("************3456"))
                .andExpect(jsonPath("$.accountType").value("SAVINGS"))
                .andExpect(jsonPath("$.availableBalance").value(1250.75));
    }

    @Test
    void getAccountSummaryReturnsNotFoundWhenAccountDoesNotExist() throws Exception {
        UUID accountId = UUID.randomUUID();
        when(accountService.getAccountSummary(accountId))
                .thenThrow(new AccountNotFoundException(accountId));

        mockMvc.perform(get("/api/accounts/{accountId}/summary", accountId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Account not found"));
    }

    @Test
    void getAccountSummaryReturnsBadRequestForMalformedId() throws Exception {
        mockMvc.perform(get("/api/accounts/not-a-uuid/summary"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
