package com.corebank.service.impl;

import com.corebank.dto.AddBeneficiaryRequest;
import com.corebank.dto.BeneficiaryDto;
import com.corebank.entity.Beneficiary;
import com.corebank.entity.Customer;
import com.corebank.exception.BeneficiaryNotFoundException;
import com.corebank.exception.ResourceNotFoundException;
import com.corebank.exception.UnauthorizedException;
import com.corebank.mapper.BankMapper;
import com.corebank.repository.BeneficiaryRepository;
import com.corebank.repository.CustomerRepository;
import com.corebank.service.BeneficiaryService;
import com.corebank.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BeneficiaryServiceImpl implements BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final CustomerRepository customerRepository;
    private final BankMapper bankMapper;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public BeneficiaryDto addBeneficiary(AddBeneficiaryRequest request, String currentUserEmail) {
        Customer customer = customerRepository.findByUserEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for user: " + currentUserEmail));

        Beneficiary beneficiary = Beneficiary.builder()
                .customer(customer)
                .beneficiaryAccount(request.getBeneficiaryAccount())
                .bankName(request.getBankName())
                .ifsc(request.getIfsc())
                .nickname(request.getNickname())
                .build();

        Beneficiary saved = beneficiaryRepository.save(beneficiary);
        notificationService.createNotification(
                customer,
                "Beneficiary Added",
                (saved.getNickname() != null ? saved.getNickname() + " (" + saved.getBeneficiaryAccount() + ")" : saved.getBeneficiaryAccount())
                        + " from " + saved.getBankName() + " is now registered. You can transfer to this payee."
        );
        return bankMapper.toBeneficiaryDto(saved);
    }

    @Override
    public List<BeneficiaryDto> getMyBeneficiaries(String currentUserEmail) {
        Customer customer = customerRepository.findByUserEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for user: " + currentUserEmail));
        return beneficiaryRepository.findByCustomerCustomerId(customer.getCustomerId()).stream()
                .map(bankMapper::toBeneficiaryDto)
                .toList();
    }

    @Override
    @Transactional
    public void deleteBeneficiary(Long beneficiaryId, String currentUserEmail) {
        Beneficiary beneficiary = beneficiaryRepository.findById(beneficiaryId)
                .orElseThrow(() -> new BeneficiaryNotFoundException("Beneficiary not found with id: " + beneficiaryId));
        if (beneficiary.getCustomer() == null || beneficiary.getCustomer().getUser() == null
                || !currentUserEmail.equalsIgnoreCase(beneficiary.getCustomer().getUser().getEmail())) {
            throw new UnauthorizedException("You are not authorized to delete this beneficiary");
        }
        beneficiaryRepository.delete(beneficiary);
    }

    @Override
    public boolean isBeneficiaryRegistered(String currentUserEmail, String beneficiaryAccount) {
        Customer customer = customerRepository.findByUserEmail(currentUserEmail).orElse(null);
        if (customer == null) return false;
        return beneficiaryRepository.existsByCustomerCustomerIdAndBeneficiaryAccount(customer.getCustomerId(), beneficiaryAccount);
    }
}
