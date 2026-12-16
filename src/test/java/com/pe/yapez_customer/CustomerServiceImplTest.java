package com.pe.yapez_customer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.pe.yapez_customer.core.repository.CustomerRepository;
import com.pe.yapez_customer.core.service.CustomerServiceImpl;
import com.pe.yapez_customer.domain.entity.Customer;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerServiceImpl customerService;

    @Test
    void getPageableCustomer_shouldReturnPageOfCustomers() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Customer customer = new Customer();
        customer.setId(1);
        Page<Customer> expectedPage = new PageImpl<>(Collections.singletonList(customer));

        when(customerRepository.findAll(pageable)).thenReturn(expectedPage);

        // Act
        Page<Customer> result = customerService.getPageableCustomer(pageable);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(1);
        verify(customerRepository).findAll(pageable);
    }

    @Test
    void getCustomerById_whenCustomerExists_shouldReturnCustomer() {
        // Arrange
        Integer customerId = 1;
        Customer customer = new Customer();
        customer.setId(customerId);

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));

        // Act
        Customer result = customerService.getCustomerById(customerId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(customerId);
        verify(customerRepository).findById(customerId);
    }

    @Test
    void getCustomerById_whenCustomerDoesNotExist_shouldReturnNull() {
        // Arrange
        Integer customerId = 1;
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        // Act
        Customer result = customerService.getCustomerById(customerId);

        // Assert
        assertThat(result).isNull();
        verify(customerRepository).findById(customerId);
    }

    @Test
    void getPageableCustomer_whenThereAreNoCustomers_shouldReturnEmptyPage() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        when(customerRepository.findAll(pageable)).thenReturn(Page.empty(pageable));

        // Act
        Page<Customer> result = customerService.getPageableCustomer(pageable);

        // Assert
        assertThat(result).isEmpty();
        verify(customerRepository).findAll(pageable);
    }
}
