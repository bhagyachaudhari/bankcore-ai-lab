package com.example.customer.service;

import com.example.customer.domain.Customer;
import com.example.customer.dto.CreateCustomerRequest;
import com.example.customer.dto.CustomerResponse;
import com.example.customer.exception.CustomerNotFoundException;
import com.example.customer.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void createCustomerSavesAndReturnsCustomerResponse() {
        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerResponse response = customerService.createCustomer(
                new CreateCustomerRequest("  Alex Morgan  ", "  alex@example.com  "));

        assertNotNull(response.id());
        assertEquals("Alex Morgan", response.name());
        assertEquals("alex@example.com", response.email());
        verify(customerRepository).save(new Customer(response.id(), "Alex Morgan", "alex@example.com"));
    }

    @Test
    void getCustomerByIdReturnsCustomerWhenItExists() {
        UUID id = UUID.randomUUID();
        Customer customer = new Customer(id, "Alex Morgan", "alex@example.com");
        when(customerRepository.findById(id)).thenReturn(Optional.of(customer));

        CustomerResponse response = customerService.getCustomerById(id);

        assertEquals(new CustomerResponse(id, "Alex Morgan", "alex@example.com"), response);
    }

    @Test
    void getCustomerByIdThrowsWhenCustomerDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> customerService.getCustomerById(id));
    }

    @Test
    void createCustomerRejectsNullRequest() {
        assertThrows(NullPointerException.class,
                () -> customerService.createCustomer(null));

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void createCustomerRejectsNullNameWhenCalledDirectly() {
        CreateCustomerRequest request =
                new CreateCustomerRequest(null, "alex@example.com");

        assertThrows(NullPointerException.class,
                () -> customerService.createCustomer(request));

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void createCustomerRejectsNullEmailWhenCalledDirectly() {
        CreateCustomerRequest request =
                new CreateCustomerRequest("Alex Morgan", null);

        assertThrows(NullPointerException.class,
                () -> customerService.createCustomer(request));

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void getCustomerByIdRejectsNullId() {
        when(customerRepository.findById(null)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,
                () -> customerService.getCustomerById(null));
    }

    @Test
    void createCustomerPropagatesRepositoryFailure() {
        RuntimeException repositoryFailure = new RuntimeException("Persistence unavailable");
        when(customerRepository.save(any(Customer.class))).thenThrow(repositoryFailure);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> customerService.createCustomer(
                        new CreateCustomerRequest("Alex Morgan", "alex@example.com")));

        assertEquals(repositoryFailure, thrown);
    }
}
