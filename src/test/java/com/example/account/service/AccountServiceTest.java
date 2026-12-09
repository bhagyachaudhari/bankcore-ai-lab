package com.example.account.service;

import com.example.account.domain.Account;
import com.example.account.dto.AccountSummaryResponse;
import com.example.account.exception.AccountNotFoundException;
import com.example.account.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void getAccountSummaryMasksAccountNumberAndReturnsAvailableBalance() {
        UUID accountId = UUID.randomUUID();
        Account account = new Account(
                accountId,
                "1234567890123456",
                "SAVINGS",
                new BigDecimal("1250.75"));
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

        AccountSummaryResponse response = accountService.getAccountSummary(accountId);

        assertEquals(accountId, response.accountId());
        assertEquals("************3456", response.maskedAccountNumber());
        assertEquals("SAVINGS", response.accountType());
        assertEquals(new BigDecimal("1250.75"), response.availableBalance());
        verify(accountRepository).findById(accountId);
    }

    @Test
    void getAccountSummaryMasksAccountNumberWhenItHasAtMostFourDigits() {
        UUID accountId = UUID.randomUUID();
        Account account = new Account(
                accountId,
                "1234",
                "CHECKING",
                BigDecimal.ZERO);
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

        AccountSummaryResponse response = accountService.getAccountSummary(accountId);

        assertEquals("****", response.maskedAccountNumber());
    }

    @Test
    void getAccountSummaryMasksOnlyFirstCharacterWhenAccountNumberHasFiveDigits() {
        UUID accountId = UUID.randomUUID();
        Account account = new Account(
                accountId,
                "12345",
                "CHECKING",
                BigDecimal.ZERO);
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

        AccountSummaryResponse response = accountService.getAccountSummary(accountId);

        assertEquals("*2345", response.maskedAccountNumber());
    }

    @Test
    void getAccountSummaryMasksEmptyAccountNumberAsEmptyString() {
        UUID accountId = UUID.randomUUID();
        Account account = new Account(
                accountId,
                "",
                "CHECKING",
                BigDecimal.ZERO);
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

        AccountSummaryResponse response = accountService.getAccountSummary(accountId);

        assertEquals("", response.maskedAccountNumber());
    }

    @Test
    void getAccountSummaryThrowsWhenAccountDoesNotExist() {
        UUID accountId = UUID.randomUUID();
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        AccountNotFoundException exception = assertThrows(AccountNotFoundException.class,
                () -> accountService.getAccountSummary(accountId));

        assertEquals("Account not found: " + accountId, exception.getMessage());
        verify(accountRepository).findById(accountId);
    }

    @Test
    void getAccountSummaryThrowsWhenAccountIdIsNull() {
        when(accountRepository.findById(null)).thenReturn(Optional.empty());

        AccountNotFoundException exception = assertThrows(AccountNotFoundException.class,
                () -> accountService.getAccountSummary(null));

        assertEquals("Account not found: null", exception.getMessage());
        verify(accountRepository).findById(null);
    }

    @Test
    void getAccountSummaryPropagatesRepositoryFailure() {
        UUID accountId = UUID.randomUUID();
        RuntimeException repositoryFailure = new RuntimeException("Database unavailable");
        when(accountRepository.findById(accountId)).thenThrow(repositoryFailure);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> accountService.getAccountSummary(accountId));

        assertTrue(thrown == repositoryFailure);
        verify(accountRepository).findById(accountId);
    }

    @Test
    void getAccountSummaryRejectsNullAccountNumber() {
        UUID accountId = UUID.randomUUID();
        Account account = new Account(
                accountId,
                null,
                "SAVINGS",
                BigDecimal.ZERO);
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

        assertThrows(NullPointerException.class,
                () -> accountService.getAccountSummary(accountId));

        verify(accountRepository).findById(accountId);
    }
}
