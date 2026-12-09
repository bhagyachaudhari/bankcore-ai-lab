package com.example.customer.controller;

import com.example.customer.dto.CreateCustomerRequest;
import com.example.customer.dto.CustomerResponse;
import com.example.customer.exception.CustomerNotFoundException;
import com.example.customer.exception.GlobalExceptionHandler;
import com.example.customer.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
@Import(GlobalExceptionHandler.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    @Test
    void createCustomerReturnsCreatedResponseAndLocation() throws Exception {
        UUID id = UUID.randomUUID();
        when(customerService.createCustomer(any(CreateCustomerRequest.class)))
                .thenReturn(new CustomerResponse(id, "Alex Morgan", "alex@example.com"));

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Alex Morgan","email":"alex@example.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/api/customers/" + id)))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Alex Morgan"))
                .andExpect(jsonPath("$.email").value("alex@example.com"));
    }

    @Test
    void createCustomerReturnsBadRequestForInvalidNameAndEmail() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":" ","email":"not-an-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.email").value("Email must be a valid email address"));
    }

    @Test
    void getCustomerReturnsCustomerWhenItExists() throws Exception {
        UUID id = UUID.randomUUID();
        when(customerService.getCustomerById(id))
                .thenReturn(new CustomerResponse(id, "Alex Morgan", "alex@example.com"));

        mockMvc.perform(get("/api/customers/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Alex Morgan"))
                .andExpect(jsonPath("$.email").value("alex@example.com"));
    }

    @Test
    void getCustomerReturnsNotFoundWhenCustomerDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();
        when(customerService.getCustomerById(id)).thenThrow(new CustomerNotFoundException(id));

        mockMvc.perform(get("/api/customers/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Customer not found"));
    }

    @Test
    void getCustomerReturnsBadRequestForMalformedId() throws Exception {
        mockMvc.perform(get("/api/customers/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createCustomerReturnsBadRequestForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed or unreadable request body"));
    }

    @Test
    void createCustomerReturnsBadRequestWhenRequiredFieldsAreMissing() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.fieldErrors.name").value("Name must not be blank"))
                .andExpect(jsonPath("$.fieldErrors.email").value("Email must not be blank"));
    }

    @Test
    void createCustomerReturnsBadRequestForNullFields() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":null,"email":null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").value("Name must not be blank"))
                .andExpect(jsonPath("$.fieldErrors.email").value("Email must not be blank"));
    }

    @Test
    void getCustomerReturnsBadRequestForMissingUuidSegment() throws Exception {
        mockMvc.perform(get("/api/customers/"))
                .andExpect(status().isNotFound());
    }
}
