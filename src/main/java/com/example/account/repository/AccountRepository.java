package com.example.account.repository;

import com.example.account.domain.Account;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository {

    Optional<Account> findById(UUID id);
}
