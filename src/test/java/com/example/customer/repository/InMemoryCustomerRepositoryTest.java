package com.example.customer.repository;

import com.example.customer.domain.Customer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void saveOverwritesCustomerWithTheSameId() {
        UUID id = UUID.randomUUID();
        Customer original = new Customer(id, "Alex Morgan", "alex@example.com");
        Customer updated = new Customer(id, "Alex Morgan Jr.", "alex.jr@example.com");

        repository.save(original);
        repository.save(updated);

        assertEquals(Optional.of(updated), repository.findById(id));
    }

    @Test
    void saveRejectsNullCustomer() {
        assertThrows(NullPointerException.class,
                () -> repository.save(null));
    }

    @Test
    void findByIdRejectsNullId() {
        assertThrows(NullPointerException.class,
                () -> repository.findById(null));
    }

    @Test
    void repositorySupportsConcurrentSavesAndReads() throws Exception {
        int customerCount = 100;
        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < customerCount; i++) {
                UUID id = UUID.randomUUID();
                Customer customer = new Customer(id, "Customer " + i, "customer" + i + "@example.com");
                futures.add(executor.submit(() -> {
                    start.await();
                    repository.save(customer);
                    return repository.findById(customer.id());
                }));
            }

            start.countDown();

            for (Future<?> future : futures) {
                Optional<?> found = (Optional<?>) future.get();
                assertTrue(found.isPresent());
            }
        } finally {
            executor.shutdownNow();
        }
    }
}
