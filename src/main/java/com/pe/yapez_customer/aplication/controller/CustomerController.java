package com.pe.yapez_customer.aplication.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pe.yapez_customer.core.service.CustomerService;
import com.pe.yapez_customer.domain.entity.Customer;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api/v1/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/all")
    public ResponseEntity<Page<Customer>> getPageableCustomer(Pageable pageable) {
        return ResponseEntity.ok(customerService.getPageableCustomer(pageable));
    }

}
