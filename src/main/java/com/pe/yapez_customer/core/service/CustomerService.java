package com.pe.yapez_customer.core.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.pe.yapez_customer.core.repository.CustomerRepository;
import com.pe.yapez_customer.domain.entity.Customer;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public List<Customer> getAllCustomer() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(Integer id) {
        return customerRepository.findById(id).orElse(null);
    }

}
