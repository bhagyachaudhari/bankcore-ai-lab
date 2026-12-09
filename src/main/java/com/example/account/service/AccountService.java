package com.example.account.service;

import com.example.account.domain.Account;
import com.example.account.dto.AccountSummaryResponse;
import com.example.account.exception.AccountNotFoundException;
import com.example.account.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AccountService {

    private static final int VISIBLE_ACCOUNT_NUMBER_DIGITS = 4;

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public AccountSummaryResponse getAccountSummary(UUID accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        return new AccountSummaryResponse(
                account.id(),
                maskAccountNumber(account.accountNumber()),
                account.accountType(),
                account.availableBalance());
    }

    private String maskAccountNumber(String accountNumber) {
        if (accountNumber.length() <= VISIBLE_ACCOUNT_NUMBER_DIGITS) {
            return "*".repeat(accountNumber.length());
        }

        int visibleDigits = VISIBLE_ACCOUNT_NUMBER_DIGITS;
        int maskedDigits = accountNumber.length() - visibleDigits;
        return "*".repeat(maskedDigits) + accountNumber.substring(maskedDigits);
    }
}
