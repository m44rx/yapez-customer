package com.pe.yapez_customer.domain.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class CustomerTest {

    @Test
    void newCustomer_shouldHaveExpectedDefaultValues() {
        Customer customer = new Customer();

        assertThat(customer.getId()).isNull();
        assertThat(customer.getCustomerSegment()).isEqualTo(Customer.CustomerSegment.REGULAR);
        assertThat(customer.getTotalSpent()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(customer.getTotalOrders()).isZero();
        assertThat(customer.getIsActive()).isTrue();
    }
}
