package com.corebank.service.impl;

import com.corebank.dto.TransactionDto;
import com.corebank.entity.Transaction;
import com.corebank.exception.ResourceNotFoundException;
import com.corebank.mapper.BankMapper;
import com.corebank.repository.TransactionRepository;
import com.corebank.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final BankMapper bankMapper;

    @Override
    public Page<TransactionDto> getAllTransactions(Pageable pageable) {
        return transactionRepository.findAll(pageable)
                .map(bankMapper::toTransactionDto);
    }

    @Override
    public TransactionDto getTransactionById(Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + transactionId));
        return bankMapper.toTransactionDto(transaction);
    }

    @Override
    public Page<TransactionDto> getTransactionsByAccount(String accountNumber, Pageable pageable) {
        return transactionRepository.findByFromAccountOrToAccount(accountNumber, accountNumber, pageable)
                .map(bankMapper::toTransactionDto);
    }

    @Override
    public Page<TransactionDto> getTransactionsByDate(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return transactionRepository.findByDateRange(startDate, endDate, pageable)
                .map(bankMapper::toTransactionDto);
    }
}
