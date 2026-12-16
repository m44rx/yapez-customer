package com.pe.yapez_customer.aplication.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.pe.yapez_customer.core.service.CustomerService;
import com.pe.yapez_customer.domain.entity.Customer;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService customerService;

    @Test
    void getAllCustomers_shouldReturnPageOfCustomersAsJson() throws Exception {
        Customer customer = new Customer();
        customer.setId(1);
        customer.setEmail("cliente@yapez.pe");
        customer.setFirstName("Ana");
        customer.setLastName("Pérez");
        customer.setDocumentType(Customer.DocumentType.DNI);
        customer.setCustomerSegment(Customer.CustomerSegment.PREMIUM);

        Page<Customer> page = new PageImpl<>(List.of(customer), PageRequest.of(0, 10), 1);
        when(customerService.getPageableCustomer(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/customer/all")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].email").value("cliente@yapez.pe"))
                .andExpect(jsonPath("$.content[0].firstName").value("Ana"))
                .andExpect(jsonPath("$.content[0].documentType").value("DNI"))
                .andExpect(jsonPath("$.content[0].customerSegment").value("PREMIUM"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.number").value(0));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(customerService).getPageableCustomer(pageableCaptor.capture());

        Pageable pageable = pageableCaptor.getValue();
        assertThat(pageable.getPageNumber()).isZero();
        assertThat(pageable.getPageSize()).isEqualTo(10);
        assertThat(pageable.getSort().isUnsorted()).isTrue();
    }

    @Test
    void getAllCustomers_shouldForwardPageAndSortParameters() throws Exception {
        when(customerService.getPageableCustomer(any(Pageable.class))).thenReturn(Page.empty());

        mockMvc.perform(get("/api/v1/customer/all")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sort", "firstName,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(customerService).getPageableCustomer(pageableCaptor.capture());

        Pageable pageable = pageableCaptor.getValue();
        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(5);
        assertThat(pageable.getSort().getOrderFor("firstName")).isNotNull();
        assertThat(pageable.getSort().getOrderFor("firstName").getDirection())
                .isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void getAllCustomers_withoutPaginationParams_shouldUseDefaultPageable() throws Exception {
        when(customerService.getPageableCustomer(any(Pageable.class))).thenReturn(Page.empty());

        mockMvc.perform(get("/api/v1/customer/all"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(customerService).getPageableCustomer(pageableCaptor.capture());

        assertThat(pageableCaptor.getValue().getPageNumber()).isZero();
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(20);
    }
}
