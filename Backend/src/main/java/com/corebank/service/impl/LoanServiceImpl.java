package com.corebank.service.impl;

import com.corebank.dto.*;
import com.corebank.entity.Account;
import com.corebank.entity.Customer;
import com.corebank.entity.Loan;
import com.corebank.entity.enums.LoanStatus;
import com.corebank.exception.AccountNotFoundException;
import com.corebank.exception.InsufficientBalanceException;
import com.corebank.exception.LoanNotFoundException;
import com.corebank.exception.ResourceNotFoundException;
import com.corebank.exception.UnauthorizedException;
import com.corebank.mapper.BankMapper;
import com.corebank.repository.AccountRepository;
import com.corebank.repository.CustomerRepository;
import com.corebank.repository.LoanRepository;
import com.corebank.service.LoanService;
import com.corebank.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final BankMapper bankMapper;
    private final NotificationService notificationService;

    private static final Double DEFAULT_INTEREST_RATE = 8.5; // 8.5% annual rate default

    @Override
    @Transactional
    public LoanDto applyLoan(ApplyLoanRequest request, String currentUserEmail) {
        Customer customer = customerRepository.findByUserEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for user: " + currentUserEmail));

        BigDecimal emi = calculateEmi(request.getAmount(), DEFAULT_INTEREST_RATE, request.getDuration());

        Loan loan = Loan.builder()
                .customer(customer)
                .loanType(request.getLoanType())
                .amount(request.getAmount())
                .interest(DEFAULT_INTEREST_RATE)
                .duration(request.getDuration())
                .emi(emi)
                .status(LoanStatus.PENDING)
                .build();

        Loan saved = loanRepository.save(loan);
        notificationService.createNotification(
                customer,
                "Loan Application Received",
                "Your " + saved.getLoanType() + " loan application for ₹" + saved.getAmount()
                        + " (EMI ₹" + saved.getEmi() + " × " + saved.getDuration() + " months) is PENDING review."
        );
        return bankMapper.toLoanDto(saved);
    }

    @Override
    public List<LoanDto> getMyLoans(String currentUserEmail) {
        Customer customer = customerRepository.findByUserEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for user: " + currentUserEmail));
        return loanRepository.findByCustomerCustomerId(customer.getCustomerId()).stream()
                .map(bankMapper::toLoanDto)
                .toList();
    }

    @Override
    public LoanDto getLoanById(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found with id: " + loanId));
        return bankMapper.toLoanDto(loan);
    }

    @Override
    public List<LoanDto> getAllLoans() {
        return loanRepository.findAll().stream()
                .map(bankMapper::toLoanDto)
                .toList();
    }

    @Override
    @Transactional
    public LoanDto approveLoan(Long loanId, String adminEmail) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found with id: " + loanId));

        loan.setStatus(LoanStatus.APPROVED);
        loan.setApprovedBy(adminEmail);
        Loan saved = loanRepository.save(loan);

        if (loan.getCustomer() != null) {
            notificationService.createNotification(
                    loan.getCustomer(),
                    "Loan Approved!",
                    "Your " + loan.getLoanType() + " loan of ₹" + loan.getAmount() + " has been approved by " + adminEmail
            );
        }

        return bankMapper.toLoanDto(saved);
    }

    @Override
    @Transactional
    public LoanDto rejectLoan(Long loanId, String adminEmail) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found with id: " + loanId));

        loan.setStatus(LoanStatus.REJECTED);
        loan.setApprovedBy(adminEmail);
        Loan saved = loanRepository.save(loan);

        if (loan.getCustomer() != null) {
            notificationService.createNotification(
                    loan.getCustomer(),
                    "Loan Application Update",
                    "Your " + loan.getLoanType() + " loan application for ₹" + loan.getAmount() + " was rejected."
            );
        }

        return bankMapper.toLoanDto(saved);
    }

    @Override
    @Transactional
    public LoanDto payEmi(PayEmiRequest request, String currentUserEmail) {
        Loan loan = loanRepository.findById(request.getLoanId())
                .orElseThrow(() -> new LoanNotFoundException("Loan not found with id: " + request.getLoanId()));

        Account account = accountRepository.findByAccountNumber(request.getAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + request.getAccountNumber()));

        if (loan.getStatus() != LoanStatus.APPROVED) {
            throw new IllegalStateException("EMI payments can only be made for approved loans");
        }
        if (loan.getCustomer() == null || loan.getCustomer().getUser() == null
                || !currentUserEmail.equalsIgnoreCase(loan.getCustomer().getUser().getEmail())
                || account.getCustomer() == null || account.getCustomer().getUser() == null
                || !currentUserEmail.equalsIgnoreCase(account.getCustomer().getUser().getEmail())) {
            throw new UnauthorizedException("You are not authorized to pay this loan from the selected account");
        }
        if (request.getAmount().compareTo(loan.getEmi()) != 0) {
            throw new IllegalArgumentException("EMI payment amount must equal the scheduled EMI of $" + loan.getEmi());
        }

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient account balance to pay EMI");
        }

        account.setBalance(account.getBalance().subtract(request.getAmount()));
        accountRepository.save(account);

        if (loan.getCustomer() != null) {
            notificationService.createNotification(
                    loan.getCustomer(),
                    "Loan EMI Payment Received",
                    "EMI payment of ₹" + request.getAmount() + " successfully processed for Loan ID " + loan.getLoanId()
            );
        }

        return bankMapper.toLoanDto(loan);
    }

    @Override
    public BigDecimal calculateEmi(BigDecimal principal, Double annualInterestRate, Integer durationMonths) {
        if (principal == null || annualInterestRate == null || durationMonths == null || durationMonths <= 0) {
            return BigDecimal.ZERO;
        }
        double r = (annualInterestRate / 12) / 100;
        double p = principal.doubleValue();
        int n = durationMonths;

        double emiVal = (p * r * Math.pow(1 + r, n)) / (Math.pow(1 + r, n) - 1);
        return BigDecimal.valueOf(emiVal).setScale(2, RoundingMode.HALF_UP);
    }
}
