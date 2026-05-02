package com.pe.yapez_customer.core.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.pe.yapez_customer.core.repository.CustomerRepository;
import com.pe.yapez_customer.domain.entity.Customer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    public Page<Customer> getPageableCustomer(Pageable pageable) {
        log.info("Fetching paginated customers");
        return customerRepository.findAll(pageable);
    }

    @Override
    public Customer getCustomerById(Integer id) {
        log.info("Fetching customer by id: {}", id);
        return customerRepository.findById(id).orElse(null);
    }

}
