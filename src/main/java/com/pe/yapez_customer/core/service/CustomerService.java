package com.pe.yapez_customer.core.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.pe.yapez_customer.domain.entity.Customer;

public interface CustomerService {

    Page<Customer> getPageableCustomer(Pageable pageable);

    Customer getCustomerById(Integer id);

}
