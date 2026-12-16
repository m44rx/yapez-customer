package com.pe.yapez_customer.core.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.pe.yapez_customer.domain.entity.Customer;
import com.pe.yapez_customer.domain.entity.CustomerPreferences;
import com.pe.yapez_customer.support.AbstractPostgresIntegrationTest;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@EnabledIf("dockerAvailable")
class CustomerRepositoryTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void saveAndFindById_shouldPersistAllFieldsIncludingJsonbPreferences() {
        Customer customer = buildCustomer("perfil");
        customer.setPhone("987654321");
        customer.setBirthDate(LocalDate.of(1990, 5, 15));
        customer.setCustomerSegment(Customer.CustomerSegment.VIP);
        customer.setTotalSpent(new BigDecimal("1500.75"));
        customer.setTotalOrders(12);
        customer.setPreferences(new CustomerPreferences("es", true, List.of("tecnologia", "hogar")));

        Customer saved = customerRepository.saveAndFlush(customer);

        assertThat(saved.getId()).isNotNull();
        entityManager.clear();

        Customer found = customerRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getEmail()).isEqualTo("cliente-perfil@yapez.pe");
        assertThat(found.getPhone()).isEqualTo("987654321");
        assertThat(found.getFirstName()).isEqualTo("Nombre perfil");
        assertThat(found.getLastName()).isEqualTo("Apellido perfil");
        assertThat(found.getDocumentType()).isEqualTo(Customer.DocumentType.DNI);
        assertThat(found.getDocumentNumber()).isEqualTo("DNI-perfil");
        assertThat(found.getBirthDate()).isEqualTo(LocalDate.of(1990, 5, 15));
        assertThat(found.getCustomerSegment()).isEqualTo(Customer.CustomerSegment.VIP);
        assertThat(found.getTotalSpent()).isEqualByComparingTo("1500.75");
        assertThat(found.getTotalOrders()).isEqualTo(12);
        assertThat(found.getIsActive()).isTrue();
        assertThat(found.getPreferences())
                .isEqualTo(new CustomerPreferences("es", true, List.of("tecnologia", "hogar")));
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(found.getUpdatedAt()).isNotNull();
    }

    @Test
    void findAll_shouldPaginateAndSortResults() {
        List<Customer> customers = new ArrayList<>();
        for (int i = 1; i <= 15; i++) {
            Customer customer = buildCustomer(String.format("%02d", i));
            customer.setFirstName("Cliente " + String.format("%02d", i));
            customers.add(customer);
        }
        customerRepository.saveAllAndFlush(customers);

        Page<Customer> page = customerRepository.findAll(
                PageRequest.of(1, 5, Sort.by(Sort.Direction.DESC, "firstName")));

        assertThat(page.getTotalElements()).isEqualTo(15);
        assertThat(page.getTotalPages()).isEqualTo(3);
        assertThat(page.getNumber()).isEqualTo(1);
        assertThat(page.getContent())
                .extracting(Customer::getFirstName)
                .containsExactly("Cliente 10", "Cliente 09", "Cliente 08", "Cliente 07", "Cliente 06");
    }

    @Test
    void save_whenEmailAlreadyExists_shouldThrowDataIntegrityViolationException() {
        customerRepository.saveAndFlush(buildCustomer("duplicado"));

        Customer duplicated = buildCustomer("duplicado");
        duplicated.setDocumentNumber("DNI-duplicado-2");

        assertThatThrownBy(() -> customerRepository.saveAndFlush(duplicated))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Customer buildCustomer(String suffix) {
        Customer customer = new Customer();
        customer.setEmail("cliente-" + suffix + "@yapez.pe");
        customer.setFirstName("Nombre " + suffix);
        customer.setLastName("Apellido " + suffix);
        customer.setDocumentType(Customer.DocumentType.DNI);
        customer.setDocumentNumber("DNI-" + suffix);
        return customer;
    }
}
