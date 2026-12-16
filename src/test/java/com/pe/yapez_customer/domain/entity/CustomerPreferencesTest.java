package com.pe.yapez_customer.domain.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class CustomerPreferencesTest {

    @Test
    void allArgsConstructor_shouldAssignAllValuesAndCompareById() {
        CustomerPreferences preferences = new CustomerPreferences("es", true, List.of("tecnologia", "hogar"));
        CustomerPreferences samePreferences = new CustomerPreferences("es", true, List.of("tecnologia", "hogar"));

        assertThat(preferences.getLanguage()).isEqualTo("es");
        assertThat(preferences.getNewsletter()).isTrue();
        assertThat(preferences.getCategoriesInterests()).containsExactly("tecnologia", "hogar");
        assertThat(preferences).isEqualTo(samePreferences).hasSameHashCodeAs(samePreferences);
    }
}
