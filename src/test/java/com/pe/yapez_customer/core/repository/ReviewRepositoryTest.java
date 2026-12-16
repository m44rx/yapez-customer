package com.pe.yapez_customer.core.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import com.pe.yapez_customer.domain.entity.Customer;
import com.pe.yapez_customer.domain.entity.Review;
import com.pe.yapez_customer.support.AbstractPostgresIntegrationTest;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@EnabledIf("dockerAvailable")
class ReviewRepositoryTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void saveAndFindById_shouldPersistReviewWithDefaultsAndCustomerLink() {
        Customer customer = persistCustomer("review");

        Review review = new Review();
        review.setCustomer(customer);
        review.setProductId(99);
        review.setRating(5);
        review.setTitle("Excelente producto");
        review.setComment("Cumplió todas mis expectativas.");

        Review saved = reviewRepository.saveAndFlush(review);

        assertThat(saved.getId()).isNotNull();
        entityManager.clear();

        Review found = reviewRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getCustomer().getId()).isEqualTo(customer.getId());
        assertThat(found.getProductId()).isEqualTo(99);
        assertThat(found.getRating()).isEqualTo(5);
        assertThat(found.getTitle()).isEqualTo("Excelente producto");
        assertThat(found.getComment()).isEqualTo("Cumplió todas mis expectativas.");
        assertThat(found.getIsVerifiedPurchase()).isFalse();
        assertThat(found.getLikesCount()).isZero();
        assertThat(found.getReported()).isFalse();
        assertThat(found.getStatus()).isEqualTo(Review.ReviewStatus.PENDING);
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(found.getUpdatedAt()).isNotNull();
    }

    private Customer persistCustomer(String suffix) {
        Customer customer = new Customer();
        customer.setEmail("cliente-" + suffix + "@yapez.pe");
        customer.setFirstName("Nombre " + suffix);
        customer.setLastName("Apellido " + suffix);
        customer.setDocumentType(Customer.DocumentType.DNI);
        customer.setDocumentNumber("DNI-" + suffix);
        return customerRepository.saveAndFlush(customer);
    }
}
