package com.corebank.service.impl;

import com.corebank.constants.BankingConstants;
import com.corebank.dto.AccountDto;
import com.corebank.dto.AccountStatusUpdateRequest;
import com.corebank.dto.CreateAccountRequest;
import com.corebank.entity.Account;
import com.corebank.entity.Customer;
import com.corebank.entity.enums.AccountStatus;
import com.corebank.exception.AccountNotFoundException;
import com.corebank.exception.InvalidTransactionException;
import com.corebank.exception.ResourceNotFoundException;
import com.corebank.mapper.BankMapper;
import com.corebank.repository.AccountRepository;
import com.corebank.repository.CustomerRepository;
import com.corebank.service.AccountService;
import com.corebank.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final BankMapper bankMapper;
    private final NotificationService notificationService;

    @Value("${banking.app.minimum-balance:1000.00}")
    private BigDecimal minimumBalance;

    @Value("${banking.app.maximum-balance:10000000.00}")
    private BigDecimal maximumBalance;

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    @Transactional
    public AccountDto createAccount(CreateAccountRequest request, String currentUserEmail) {
        Customer customer;
        if (request.getCustomerId() != null) {
            customer = customerRepository.findById(request.getCustomerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId()));
        } else {
            customer = customerRepository.findByUserEmail(currentUserEmail)
                    .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for user: " + currentUserEmail));
        }

        if (request.getInitialDeposit().compareTo(minimumBalance) < 0) {
            throw new InvalidTransactionException("Initial deposit must be at least minimum balance of $" + minimumBalance);
        }
        if (request.getInitialDeposit().compareTo(maximumBalance) > 0) {
            throw new InvalidTransactionException("Initial deposit cannot exceed maximum balance of $" + maximumBalance);
        }

        String accountNumber = generateUniqueAccountNumber();

        Account account = Account.builder()
                .customer(customer)
                .accountNumber(accountNumber)
                .accountType(request.getAccountType())
                .balance(request.getInitialDeposit())
                .currency(request.getCurrency() != null ? request.getCurrency() : BankingConstants.DEFAULT_CURRENCY)
                .status(AccountStatus.ACTIVE)
                .build();

        Account saved = accountRepository.save(account);
        notificationService.createNotification(
                customer,
                "Account Opened",
                "Your " + saved.getAccountType() + " account " + saved.getAccountNumber()
                        + " is ACTIVE with balance ₹" + saved.getBalance() + "."
        );
        return bankMapper.toAccountDto(saved);
    }

    @Override
    public List<AccountDto> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(bankMapper::toAccountDto)
                .toList();
    }

    @Override
    public AccountDto getAccountById(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + accountId));
        return bankMapper.toAccountDto(account);
    }

    @Override
    public AccountDto getAccountByNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with number: " + accountNumber));
        return bankMapper.toAccountDto(account);
    }

    @Override
    public List<AccountDto> getAccountsByCustomer(Long customerId) {
        return accountRepository.findByCustomerCustomerId(customerId).stream()
                .map(bankMapper::toAccountDto)
                .toList();
    }

    @Override
    public List<AccountDto> getMyAccounts(String currentUserEmail) {
        Customer customer = customerRepository.findByUserEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for user: " + currentUserEmail));
        return accountRepository.findByCustomer(customer).stream()
                .map(bankMapper::toAccountDto)
                .toList();
    }

    @Override
    @Transactional
    public AccountDto updateAccountStatus(Long accountId, AccountStatusUpdateRequest request) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + accountId));
        account.setStatus(request.getStatus());
        Account updated = accountRepository.save(account);
        return bankMapper.toAccountDto(updated);
    }

    @Override
    @Transactional
    public void closeAccount(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + accountId));
        account.setStatus(AccountStatus.CLOSED);
        accountRepository.save(account);
    }

    private String generateUniqueAccountNumber() {
        String accountNumber;
        do {
            long number = 1000000000L + (long) (RANDOM.nextDouble() * 9000000000L);
            accountNumber = String.valueOf(number);
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }
}
