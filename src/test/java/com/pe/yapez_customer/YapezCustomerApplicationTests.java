package com.pe.yapez_customer;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import com.pe.yapez_customer.core.repository.AddressRepository;
import com.pe.yapez_customer.core.repository.CustomerRepository;
import com.pe.yapez_customer.core.repository.ReviewRepository;
import com.pe.yapez_customer.core.service.CustomerService;
import com.pe.yapez_customer.core.service.DataSeederService;
import com.pe.yapez_customer.domain.entity.Address;
import com.pe.yapez_customer.domain.entity.Customer;
import com.pe.yapez_customer.domain.entity.CustomerPreferences;
import com.pe.yapez_customer.domain.entity.Review;
import com.pe.yapez_customer.support.AbstractPostgresIntegrationTest;

@SpringBootTest
@EnabledIf("dockerAvailable")
class YapezCustomerApplicationTests extends AbstractPostgresIntegrationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private DataSeederService dataSeederService;

	@Test
	void contextLoads() {
		assertThat(applicationContext).isNotNull();
		assertThat(customerService).isNotNull();
	}

    @Test
    @Transactional
    void customerService_shouldReadCustomerPersistedInPostgres() {
        Customer customer = new Customer();
        customer.setEmail("integracion@yapez.pe");
        customer.setFirstName("Ana");
        customer.setLastName("Pérez");
        customer.setDocumentType(Customer.DocumentType.DNI);
        customer.setDocumentNumber("DNI-integracion");
        customer.setBirthDate(LocalDate.of(1992, 8, 20));
        customer.setPreferences(new CustomerPreferences("es", true, List.of("tecnologia")));

        Customer saved = customerRepository.saveAndFlush(customer);

        Customer found = customerService.getCustomerById(saved.getId());
        assertThat(found).isNotNull();
        assertThat(found.getEmail()).isEqualTo("integracion@yapez.pe");
        assertThat(found.getPreferences().getCategoriesInterests()).containsExactly("tecnologia");

        Page<Customer> page = customerService.getPageableCustomer(PageRequest.of(0, 10));
        assertThat(page.getContent()).extracting(Customer::getId).contains(saved.getId());
    }

    @Test
    @Transactional
    void dataSeederService_shouldPersistFullCustomerData() {
        Customer seeded = dataSeederService.seedSingleCustomerFullData();

        assertThat(seeded.getId()).isNotNull();

        List<Address> addresses = addressRepository.findAll().stream()
                .filter(address -> address.getCustomer().getId().equals(seeded.getId()))
                .toList();
        assertThat(addresses).hasSizeBetween(1, 2);

        List<Review> reviews = reviewRepository.findAll().stream()
                .filter(review -> review.getCustomer().getId().equals(seeded.getId()))
                .toList();
        assertThat(reviews).hasSizeBetween(0, 3);

        Customer reloaded = customerRepository.findById(seeded.getId()).orElseThrow();
        assertThat(reloaded.getPreferences()).isEqualTo(seeded.getPreferences());
    }
}
