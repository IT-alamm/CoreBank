package com.corebank.service.impl;

import com.corebank.dto.*;
import com.corebank.entity.enums.CardStatus;
import com.corebank.entity.enums.LoanStatus;
import com.corebank.mapper.BankMapper;
import com.corebank.repository.*;
import com.corebank.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final LoanRepository loanRepository;
    private final CardRepository cardRepository;
    private final AuditLogRepository auditLogRepository;
    private final BankMapper bankMapper;

    @Override
    public DashboardStatsDto getDashboardStats() {
        LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);

        long totalUsers = userRepository.count();
        long totalAccounts = accountRepository.count();
        long todaysTransactions = transactionRepository.countByCreatedAtAfter(startOfDay);
        long todaysLoans = loanRepository.countByCreatedAtAfter(startOfDay);
        long activeCards = cardRepository.countByStatus(CardStatus.ACTIVE);
        long blockedCards = cardRepository.countByStatus(CardStatus.BLOCKED);
        long pendingLoans = loanRepository.countByStatus(LoanStatus.PENDING);

        BigDecimal totalBalance = accountRepository.getTotalBankBalance();
        if (totalBalance == null) {
            totalBalance = BigDecimal.ZERO;
        }

        return DashboardStatsDto.builder()
                .totalUsers(totalUsers)
                .totalAccounts(totalAccounts)
                .todaysTransactions(todaysTransactions)
                .todaysLoans(todaysLoans)
                .activeCards(activeCards)
                .blockedCards(blockedCards)
                .pendingLoans(pendingLoans)
                .totalBalance(totalBalance)
                .build();
    }

    @Override
    public List<CustomerDto> getAllUsers() {
        return customerRepository.findAll().stream().map(bankMapper::toCustomerDto).toList();
    }

    @Override
    public List<AccountDto> getAllAccounts() {
        return accountRepository.findAll().stream().map(bankMapper::toAccountDto).toList();
    }

    @Override
    public List<TransactionDto> getAllTransactions() {
        return transactionRepository.findAll().stream().map(bankMapper::toTransactionDto).toList();
    }

    @Override
    public List<LoanDto> getAllLoans() {
        return loanRepository.findAll().stream().map(bankMapper::toLoanDto).toList();
    }

    @Override
    public List<CardDto> getAllCards() {
        return cardRepository.findAll().stream().map(bankMapper::toCardDto).toList();
    }

    @Override
    public List<AuditLogDto> getAllAuditLogs() {
        return auditLogRepository.findAllByOrderByCreatedAtDesc().stream().map(bankMapper::toAuditLogDto).toList();
    }
}
