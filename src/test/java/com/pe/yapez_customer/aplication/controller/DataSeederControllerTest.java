package com.pe.yapez_customer.aplication.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.pe.yapez_customer.core.service.DataSeederService;
import com.pe.yapez_customer.domain.entity.Customer;

@WebMvcTest(DataSeederController.class)
class DataSeederControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DataSeederService dataSeederService;

    @Test
    void generateRandomCustomer_shouldReturnCreatedWithGeneratedCustomerId() throws Exception {
        Customer customer = new Customer();
        customer.setId(42);

        when(dataSeederService.seedSingleCustomerFullData()).thenReturn(customer);

        mockMvc.perform(post("/api/v1/seeder/customers"))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Data generated successfully"))
                .andExpect(jsonPath("$.customerId").value(42));

        verify(dataSeederService).seedSingleCustomerFullData();
    }
}
