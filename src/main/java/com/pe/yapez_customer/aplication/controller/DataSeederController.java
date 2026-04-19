
package com.pe.yapez_customer.aplication.controller;

import com.pe.yapez_customer.core.service.CustomerService;
import com.pe.yapez_customer.core.service.DataSeederService;
import com.pe.yapez_customer.domain.entity.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/v1/seeder")
@RequiredArgsConstructor
public class DataSeederController {

    private final DataSeederService dataSeederService;
    private final CustomerService customerService;

    @PostMapping("/customers")
    public ResponseEntity<Map<String, Object>> generateRandomCustomer() {
        Customer customer = dataSeederService.seedSingleCustomerFullData();
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Data generated successfully",
                "customerId", customer.getId()));
    }

    @GetMapping("/customer-list")
    public ResponseEntity<List<Customer>> getAllCustomers(@RequestParam String param) {
        return ResponseEntity.ok(customerService.getAllCustomer());
    }

}
