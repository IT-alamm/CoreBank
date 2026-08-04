package com.corebank.service;

import com.corebank.dto.CustomerDto;
import com.corebank.dto.CustomerUpdateRequest;

import java.util.List;

public interface CustomerService {
    List<CustomerDto> getAllCustomers();
    CustomerDto getCustomerById(Long customerId);
    CustomerDto getCustomerByEmail(String email);
    CustomerDto updateCustomer(Long customerId, CustomerUpdateRequest request);
    void deleteCustomer(Long customerId);
}
