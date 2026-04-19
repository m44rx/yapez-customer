package com.pe.yapez_customer.domain.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerPreferences {
    private String language;
    private Boolean newsletter;
    private List<String> categoriesInterests;
}

