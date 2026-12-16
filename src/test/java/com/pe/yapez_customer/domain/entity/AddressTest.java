package com.pe.yapez_customer.domain.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AddressTest {

    @Test
    void newAddress_shouldHaveExpectedDefaultValues() {
        Address address = new Address();

        assertThat(address.getId()).isNull();
        assertThat(address.getAddressType()).isEqualTo(Address.AddressType.SHIPPING);
        assertThat(address.getCountry()).isEqualTo("España");
        assertThat(address.getIsDefault()).isFalse();
    }
}
