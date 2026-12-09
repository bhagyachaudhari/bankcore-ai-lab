package com.example.account.controller;

import com.example.account.dto.AccountSummaryResponse;
import com.example.account.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/{accountId}/summary")
    public ResponseEntity<AccountSummaryResponse> getAccountSummary(
            @PathVariable UUID accountId) {
        return ResponseEntity.ok(accountService.getAccountSummary(accountId));
    }
}
