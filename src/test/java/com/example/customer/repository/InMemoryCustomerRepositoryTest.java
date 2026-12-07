package com.example.customer.repository;

import com.example.customer.domain.Customer;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InMemoryCustomerRepositoryTest {

    private final InMemoryCustomerRepository repository = new InMemoryCustomerRepository();

    @Test
    void saveAndFindByIdReturnsCustomer() {
        Customer customer = new Customer(UUID.randomUUID(), "Alex Morgan", "alex@example.com");

        repository.save(customer);

        assertEquals(Optional.of(customer), repository.findById(customer.id()));
    }

    @Test
    void findByIdReturnsEmptyWhenCustomerDoesNotExist() {
        assertEquals(Optional.empty(), repository.findById(UUID.randomUUID()));
    }
}
