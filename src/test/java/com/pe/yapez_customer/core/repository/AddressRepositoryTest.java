package com.pe.yapez_customer.core.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import com.pe.yapez_customer.domain.entity.Address;
import com.pe.yapez_customer.domain.entity.Customer;
import com.pe.yapez_customer.support.AbstractPostgresIntegrationTest;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@EnabledIf("dockerAvailable")
class AddressRepositoryTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void saveAndFindById_shouldPersistAddressLinkedToCustomer() {
        Customer customer = persistCustomer("direccion");

        Address address = new Address();
        address.setCustomer(customer);
        address.setAddressType(Address.AddressType.BILLING);
        address.setStreet("Av. Principal");
        address.setNumber("123");
        address.setComplement("Piso 2");
        address.setNeighborhood("Centro");
        address.setCity("Lima");
        address.setState("Lima");
        address.setPostalCode("15001");
        address.setLatitude(new BigDecimal("-12.04637400"));
        address.setLongitude(new BigDecimal("-77.04279300"));
        address.setIsDefault(true);

        Address saved = addressRepository.saveAndFlush(address);

        assertThat(saved.getId()).isNotNull();
        entityManager.clear();

        Address found = addressRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getCustomer().getId()).isEqualTo(customer.getId());
        assertThat(found.getAddressType()).isEqualTo(Address.AddressType.BILLING);
        assertThat(found.getStreet()).isEqualTo("Av. Principal");
        assertThat(found.getNumber()).isEqualTo("123");
        assertThat(found.getComplement()).isEqualTo("Piso 2");
        assertThat(found.getNeighborhood()).isEqualTo("Centro");
        assertThat(found.getCity()).isEqualTo("Lima");
        assertThat(found.getState()).isEqualTo("Lima");
        assertThat(found.getPostalCode()).isEqualTo("15001");
        assertThat(found.getLatitude()).isEqualByComparingTo("-12.04637400");
        assertThat(found.getLongitude()).isEqualByComparingTo("-77.04279300");
        assertThat(found.getIsDefault()).isTrue();
        assertThat(found.getCreatedAt()).isNotNull();
    }

    @Test
    void save_shouldApplyDefaultValuesWhenNotProvided() {
        Customer customer = persistCustomer("defaults");

        Address address = new Address();
        address.setCustomer(customer);
        address.setStreet("Calle Nueva");
        address.setCity("Bogotá");
        address.setState("Cundinamarca");
        address.setPostalCode("110111");

        Address saved = addressRepository.saveAndFlush(address);

        entityManager.clear();

        Address found = addressRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getAddressType()).isEqualTo(Address.AddressType.SHIPPING);
        assertThat(found.getCountry()).isEqualTo("España");
        assertThat(found.getIsDefault()).isFalse();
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
