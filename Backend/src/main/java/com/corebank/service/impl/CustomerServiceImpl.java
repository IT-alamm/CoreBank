package com.corebank.service.impl;

import com.corebank.dto.CustomerDto;
import com.corebank.dto.CustomerUpdateRequest;
import com.corebank.entity.Customer;
import com.corebank.entity.User;
import com.corebank.exception.ResourceNotFoundException;
import com.corebank.mapper.BankMapper;
import com.corebank.repository.CustomerRepository;
import com.corebank.repository.UserRepository;
import com.corebank.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final BankMapper bankMapper;

    @Override
    public List<CustomerDto> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(bankMapper::toCustomerDto)
                .toList();
    }

    @Override
    public CustomerDto getCustomerById(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));
        return bankMapper.toCustomerDto(customer);
    }

    @Override
    public CustomerDto getCustomerByEmail(String email) {
        Customer customer = customerRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for email: " + email));
        return bankMapper.toCustomerDto(customer);
    }

    @Override
    @Transactional
    public CustomerDto updateCustomer(Long customerId, CustomerUpdateRequest request) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

        User user = customer.getUser();
        if (request.getName() != null) user.setName(request.getName());
        if (request.getEmail() != null) user.setEmail(request.getEmail());
        if (request.getMobile() != null) user.setMobile(request.getMobile());
        userRepository.save(user);

        if (request.getAadhaar() != null) customer.setAadhaar(request.getAadhaar());
        if (request.getPan() != null) customer.setPan(request.getPan());
        if (request.getDob() != null) customer.setDob(request.getDob());
        if (request.getAddress() != null) customer.setAddress(request.getAddress());
        if (request.getKycStatus() != null) customer.setKycStatus(request.getKycStatus());

        Customer updated = customerRepository.save(customer);
        return bankMapper.toCustomerDto(updated);
    }

    @Override
    @Transactional
    public void deleteCustomer(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));
        customerRepository.delete(customer);
        userRepository.delete(customer.getUser());
    }
}
