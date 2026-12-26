package com.pe.yapez_customer.core.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pe.yapez_customer.core.repository.AddressRepository;
import com.pe.yapez_customer.core.repository.CustomerRepository;
import com.pe.yapez_customer.core.repository.ReviewRepository;
import com.pe.yapez_customer.domain.entity.Address;
import com.pe.yapez_customer.domain.entity.Customer;
import com.pe.yapez_customer.domain.entity.CustomerPreferences;
import com.pe.yapez_customer.domain.entity.Review;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataSeederService {

    private final CustomerRepository customerRepository;
    private final AddressRepository addressRepository;
    private final ReviewRepository reviewRepository;

    // Usamos Locale en español para obtener nombres y direcciones locales
    private final Faker faker = new Faker(Locale.forLanguageTag("es"));

    @Transactional
    public Customer seedSingleCustomerFullData() {
        log.info("[UPLOAD-INFO] Init process");
        // 1. Crear y guardar el Customer
        Customer customer = new Customer();
        customer.setFirstName(faker.name().firstName());
        customer.setLastName(faker.name().lastName());

        // Usamos UUID para evitar Unique Constraint Violations en stress tests
        // concurrentes
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        customer.setEmail(faker.internet().username() + "_" + uniqueId + "@yapez.pe");
        customer.setPhone(faker.number().digits(9) + uniqueId.substring(0, 4));
        customer.setDocumentType(Customer.DocumentType.DNI);
        customer.setDocumentNumber(faker.number().digits(8) + uniqueId.substring(0, 4));

        LocalDate birthDate = faker.date().birthday(18, 65).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        customer.setBirthDate(birthDate);
        customer.setCustomerSegment(Customer.CustomerSegment.values()[faker.number().numberBetween(0,
                Customer.CustomerSegment.values().length)]);

        CustomerPreferences preferences = new CustomerPreferences(
                "es",
                faker.bool().bool(),
                List.of(faker.commerce().department(), faker.commerce().department()));
        customer.setPreferences(preferences);

        // Guardamos para obtener el ID generado por PostgreSQL
        Customer savedCustomer = customerRepository.save(customer);
        if (log.isInfoEnabled()) {
            log.info("[UPLOAD-INFO] Save customer: {}", savedCustomer.getId());
        }

        // 2. Crear y guardar Address (1 o 2 direcciones por cliente)
        int numAddresses = faker.number().numberBetween(1, 3);
        for (int i = 0; i < numAddresses; i++) {
            Address address = new Address();
            address.setCustomer(savedCustomer);
            address.setAddressType(
                    Address.AddressType.values()[faker.number().numberBetween(0, Address.AddressType.values().length)]);
            address.setStreet(faker.address().streetName());
            address.setNumber(faker.address().buildingNumber());
            address.setCity(faker.address().city());
            address.setState(faker.address().state());
            address.setPostalCode(faker.address().zipCode());
            address.setLatitude(BigDecimal.valueOf(faker.number().randomDouble(6, -90, 90)));
            address.setLongitude(BigDecimal.valueOf(faker.number().randomDouble(6, -180, 180)));
            address.setIsDefault(i == 0); // La primera dirección será la default
            var saveAddressaddress = addressRepository.save(address);
            if (log.isInfoEnabled()) {
                log.info("[UPLOAD-INFO] Save customer address: {}", saveAddressaddress.getId());
            }
        }

        // 3. Crear y guardar Reviews (0 a 3 reseñas aleatorias)
        int numReviews = faker.number().numberBetween(0, 4);
        for (int i = 0; i < numReviews; i++) {
            Review review = new Review();
            review.setCustomer(savedCustomer);
            review.setProductId(faker.number().numberBetween(1, 100)); // Simulamos un ID de yapez-catalog
            review.setRating(faker.number().numberBetween(1, 6)); // Rating del 1 al 5
            review.setTitle(faker.lorem().sentence(3));
            review.setComment(faker.lorem().paragraph(2));
            var reviewSave = reviewRepository.save(review);
            if (log.isInfoEnabled()) {
                log.info("[UPLOAD-INFO] Save customer review: {}", reviewSave.getId());
            }
        }
        return savedCustomer;
    }
}