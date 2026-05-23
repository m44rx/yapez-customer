package com.pe.yapez_customer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pe.yapez_customer.core.repository.AddressRepository;
import com.pe.yapez_customer.core.repository.CustomerRepository;
import com.pe.yapez_customer.core.repository.ReviewRepository;
import com.pe.yapez_customer.core.service.DataSeederService;
import com.pe.yapez_customer.domain.entity.Address;
import com.pe.yapez_customer.domain.entity.Customer;
import com.pe.yapez_customer.domain.entity.Review;

@ExtendWith(MockitoExtension.class)
class DataSeederServiceTest {

    @Mock
    private CustomerRepository customerRepository;
    
    @Mock
    private AddressRepository addressRepository;
    
    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private DataSeederService dataSeederService;

    @Test
    void seedSingleCustomerFullData_shouldCreateAndSaveFakerEntities() {
        // Arrange
        Customer savedCustomer = new Customer();
        savedCustomer.setId(1);
        
        Address savedAddress = new Address();
        savedAddress.setId(1);
        
        Review savedReview = new Review();
        savedReview.setId(1);

        when(customerRepository.save(any(Customer.class))).thenReturn(savedCustomer);
        when(addressRepository.save(any(Address.class))).thenReturn(savedAddress);
        lenient().when(reviewRepository.save(any(Review.class))).thenReturn(savedReview);

        // Act
        dataSeederService.seedSingleCustomerFullData();

        // Assert
        verify(customerRepository).save(any(Customer.class));
        verify(addressRepository, atLeastOnce()).save(any(Address.class));
    }
}
