package com.example.account.repository;

import com.example.account.domain.Account;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InMemoryAccountRepositoryTest {

    private final InMemoryAccountRepository repository = new InMemoryAccountRepository();

    @Test
    void findByIdReturnsDocumentedDemoAccount() {
        Account demoAccount = repository.findById(InMemoryAccountRepository.DEMO_ACCOUNT_ID)
                .orElseThrow();

        assertEquals(InMemoryAccountRepository.DEMO_ACCOUNT_ID, demoAccount.id());
        assertEquals("SAVINGS", demoAccount.accountType());
        assertEquals("1234567890123456", demoAccount.accountNumber());
    }

    @Test
    void findByIdReturnsEmptyWhenAccountDoesNotExist() {
        assertEquals(Optional.empty(), repository.findById(UUID.randomUUID()));
    }
}
