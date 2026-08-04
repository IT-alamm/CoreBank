package com.corebank.service;

import com.corebank.dto.TransactionDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface TransactionService {
    Page<TransactionDto> getAllTransactions(Pageable pageable);
    TransactionDto getTransactionById(Long transactionId);
    Page<TransactionDto> getTransactionsByAccount(String accountNumber, Pageable pageable);
    Page<TransactionDto> getTransactionsByDate(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
}
