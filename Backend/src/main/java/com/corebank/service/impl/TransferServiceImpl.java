package com.corebank.service.impl;

import com.corebank.audit.AuditService;
import com.corebank.dto.TransferRequest;
import com.corebank.dto.TransferResponse;
import com.corebank.entity.Account;
import com.corebank.entity.Transaction;
import com.corebank.entity.enums.AccountStatus;
import com.corebank.entity.enums.TransactionStatus;
import com.corebank.entity.enums.TransactionType;
import com.corebank.exception.AccountNotFoundException;
import com.corebank.exception.InsufficientBalanceException;
import com.corebank.exception.InvalidTransactionException;
import com.corebank.exception.UnauthorizedException;
import com.corebank.repository.AccountRepository;
import com.corebank.repository.TransactionRepository;
import com.corebank.service.BeneficiaryService;
import com.corebank.service.NotificationService;
import com.corebank.service.TransferService;
import com.corebank.util.ReferenceNumberGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransferServiceImpl implements TransferService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final BeneficiaryService beneficiaryService;

    @Value("${banking.app.maximum-balance:10000000.00}")
    private BigDecimal maximumBalance;

    @Override
    @Transactional
    public TransferResponse transferFunds(TransferRequest request, String currentUserEmail, String ipAddress) {
        if (request.getFromAccount().equals(request.getToAccount())) {
            throw new InvalidTransactionException("Source and destination account numbers cannot be identical");
        }

        // 1. Check Sender Account
        Account senderAccount = accountRepository.findByAccountNumber(request.getFromAccount())
                .orElseThrow(() -> new AccountNotFoundException("Sender account not found: " + request.getFromAccount()));

        if (senderAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidTransactionException("Sender account is not ACTIVE. Current status: " + senderAccount.getStatus());
        }
        if (senderAccount.getCustomer() == null || senderAccount.getCustomer().getUser() == null
                || !currentUserEmail.equalsIgnoreCase(senderAccount.getCustomer().getUser().getEmail())) {
            throw new UnauthorizedException("You are not authorized to transfer funds from this account");
        }

        // 2. Check Receiver Account
        Account receiverAccount = accountRepository.findByAccountNumber(request.getToAccount())
                .orElseThrow(() -> new AccountNotFoundException("Receiver account not found: " + request.getToAccount()));

        if (receiverAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidTransactionException("Receiver account is not ACTIVE. Current status: " + receiverAccount.getStatus());
        }
        if (!beneficiaryService.isBeneficiaryRegistered(currentUserEmail, receiverAccount.getAccountNumber())) {
            throw new InvalidTransactionException("Destination account must be registered as a beneficiary before transfer");
        }

        // 3. Check Balance
        if (senderAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient account balance. Available: $" + senderAccount.getBalance() + ", Requested: $" + request.getAmount());
        }
        if (maximumBalance != null && receiverAccount.getBalance().add(request.getAmount()).compareTo(maximumBalance) > 0) {
            throw new InvalidTransactionException("Transfer would exceed the recipient account maximum balance of $" + maximumBalance);
        }

        // 4. Debit & Credit
        senderAccount.setBalance(senderAccount.getBalance().subtract(request.getAmount()));
        receiverAccount.setBalance(receiverAccount.getBalance().add(request.getAmount()));

        accountRepository.save(senderAccount);
        accountRepository.save(receiverAccount);

        // 5. Save Transaction Record
        String refNo = ReferenceNumberGenerator.transferReference();
        Transaction transaction = Transaction.builder()
                .fromAccount(senderAccount.getAccountNumber())
                .toAccount(receiverAccount.getAccountNumber())
                .amount(request.getAmount())
                .transactionType(TransactionType.TRANSFER)
                .status(TransactionStatus.SUCCESS)
                .referenceNumber(refNo)
                .remarks(request.getRemarks() != null ? request.getRemarks() : "Fund transfer")
                .build();

        Transaction savedTx = transactionRepository.save(transaction);

        // 6. Create Audit Log
        Long userId = senderAccount.getCustomer() != null && senderAccount.getCustomer().getUser() != null
                ? senderAccount.getCustomer().getUser().getId() : null;
        auditService.logAction(userId, "FUND_TRANSFER_SUCCESS: Ref " + refNo + ", Amount $" + request.getAmount(), ipAddress);

        // 7. Send Notifications
        if (senderAccount.getCustomer() != null) {
            notificationService.createNotification(
                    senderAccount.getCustomer(),
                    "Fund Transfer Debited",
                    "Amount of $" + request.getAmount() + " transferred to Account " + receiverAccount.getAccountNumber() + ". Ref: " + refNo
            );
        }

        if (receiverAccount.getCustomer() != null) {
            notificationService.createNotification(
                    receiverAccount.getCustomer(),
                    "Fund Transfer Credited",
                    "Amount of $" + request.getAmount() + " credited from Account " + senderAccount.getAccountNumber() + ". Ref: " + refNo
            );
        }

        return TransferResponse.builder()
                .referenceNumber(savedTx.getReferenceNumber())
                .fromAccount(savedTx.getFromAccount())
                .toAccount(savedTx.getToAccount())
                .amount(savedTx.getAmount())
                .status(savedTx.getStatus())
                .remarks(savedTx.getRemarks())
                .timestamp(LocalDateTime.now())
                .build();
    }
}
