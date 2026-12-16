package com.pe.yapez_customer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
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
    void seedSingleCustomerFullData_shouldSaveConsistentGeneratedCustomer() {
        // Arrange
        Customer savedCustomer = new Customer();
        savedCustomer.setId(1);

        List<Address> savedAddresses = new ArrayList<>();
        List<Review> savedReviews = new ArrayList<>();

        when(customerRepository.save(any(Customer.class))).thenReturn(savedCustomer);
        when(addressRepository.save(any(Address.class))).thenAnswer(invocation -> {
            Address address = invocation.getArgument(0);
            savedAddresses.add(address);
            return address;
        });
        // El número de reseñas es aleatorio (puede ser 0), por eso el stub es lenient
        lenient().when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> {
            Review review = invocation.getArgument(0);
            savedReviews.add(review);
            return review;
        });

        // Act
        Customer result = dataSeederService.seedSingleCustomerFullData();

        // Assert
        assertThat(result).isSameAs(savedCustomer);

        ArgumentCaptor<Customer> customerCaptor = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).save(customerCaptor.capture());

        Customer customer = customerCaptor.getValue();
        assertThat(customer.getFirstName()).isNotBlank();
        assertThat(customer.getLastName()).isNotBlank();
        assertThat(customer.getEmail()).isNotBlank().endsWith("@yapez.pe").contains("_");
        assertThat(customer.getEmail().length()).isLessThanOrEqualTo(255);
        assertThat(customer.getPhone()).isNotBlank().hasSize(13);
        assertThat(customer.getDocumentType()).isEqualTo(Customer.DocumentType.DNI);
        assertThat(customer.getDocumentNumber()).isNotBlank().hasSize(12);
        LocalDate today = LocalDate.now();
        assertThat(customer.getBirthDate())
                .isNotNull()
                .isBetween(today.minusYears(66), today.minusYears(17));
        assertThat(customer.getCustomerSegment())
                .isNotNull()
                .isIn((Object[]) Customer.CustomerSegment.values());
        assertThat(customer.getPreferences()).isNotNull();
        assertThat(customer.getPreferences().getLanguage()).isEqualTo("es");
        assertThat(customer.getPreferences().getNewsletter()).isNotNull();
        assertThat(customer.getPreferences().getCategoriesInterests()).hasSize(2);

        assertThat(savedAddresses).hasSizeBetween(1, 2);
        verify(addressRepository, org.mockito.Mockito.times(savedAddresses.size()))
                .save(any(Address.class));
        for (int i = 0; i < savedAddresses.size(); i++) {
            Address address = savedAddresses.get(i);
            assertThat(address.getCustomer()).isSameAs(savedCustomer);
            assertThat(address.getAddressType()).isNotNull();
            assertThat(address.getStreet()).isNotBlank();
            assertThat(address.getNumber()).isNotBlank();
            assertThat(address.getCity()).isNotBlank();
            assertThat(address.getState()).isNotBlank();
            assertThat(address.getPostalCode()).isNotBlank();
            assertThat(address.getLatitude())
                    .isNotNull()
                    .isBetween(BigDecimal.valueOf(-90), BigDecimal.valueOf(90));
            assertThat(address.getLongitude())
                    .isNotNull()
                    .isBetween(BigDecimal.valueOf(-180), BigDecimal.valueOf(180));
            assertThat(address.getIsDefault()).isEqualTo(i == 0);
        }

        assertThat(savedReviews).hasSizeBetween(0, 3);
        verify(reviewRepository, org.mockito.Mockito.times(savedReviews.size()))
                .save(any(Review.class));
        for (Review review : savedReviews) {
            assertThat(review.getCustomer()).isSameAs(savedCustomer);
            assertThat(review.getProductId()).isNotNull().isBetween(1, 99);
            assertThat(review.getRating()).isNotNull().isBetween(1, 5);
            assertThat(review.getTitle()).isNotBlank();
            assertThat(review.getComment()).isNotBlank();
        }
    }
}
