package com.example.account.repository;

import com.example.account.domain.Account;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class InMemoryAccountRepository implements AccountRepository {

    public static final UUID DEMO_ACCOUNT_ID =
            UUID.fromString("11111111-1111-4111-8111-111111111111");

    private final ConcurrentMap<UUID, Account> accounts = new ConcurrentHashMap<>();

    public InMemoryAccountRepository() {
        Account demoAccount = new Account(
                DEMO_ACCOUNT_ID,
                "1234567890123456",
                "SAVINGS",
                new BigDecimal("1250.75"));
        accounts.put(demoAccount.id(), demoAccount);
    }

    @Override
    public Optional<Account> findById(UUID id) {
        return Optional.ofNullable(accounts.get(id));
    }
}
