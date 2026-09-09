package com.corebank.service.impl;

import com.corebank.audit.AuditService;
import com.corebank.dto.TransferRequest;
import com.corebank.dto.TransferResponse;
import com.corebank.entity.Account;
import com.corebank.entity.Transaction;
import com.corebank.entity.User;
import com.corebank.entity.enums.AccountStatus;
import com.corebank.entity.enums.Role;
import com.corebank.entity.enums.TransactionStatus;
import com.corebank.entity.enums.TransactionType;
import com.corebank.exception.AccountNotFoundException;
import com.corebank.exception.InsufficientBalanceException;
import com.corebank.exception.InvalidTransactionException;
import com.corebank.exception.ResourceNotFoundException;
import com.corebank.exception.UnauthorizedException;
import com.corebank.repository.AccountRepository;
import com.corebank.repository.TransactionRepository;
import com.corebank.repository.UserRepository;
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
    private final UserRepository userRepository;

    @Value("${banking.app.maximum-balance:10000000.00}")
    private BigDecimal maximumBalance;

    @Override
    @Transactional
    public TransferResponse transferFunds(TransferRequest request, String currentUserEmail, String ipAddress) {
        return executeTransfer(request, currentUserEmail, ipAddress, false);
    }

    @Override
    @Transactional
    public TransferResponse adminTransfer(TransferRequest request, String adminEmail, String ipAddress) {
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + adminEmail));
        if (admin.getRole() != Role.ADMIN && admin.getRole() != Role.MANAGER) {
            throw new UnauthorizedException("Only ADMIN or MANAGER can perform admin transfers");
        }
        return executeTransfer(request, adminEmail, ipAddress, true);
    }

    private TransferResponse executeTransfer(TransferRequest request, String currentUserEmail, String ipAddress, boolean adminBypass) {
        if (request.getFromAccount().equals(request.getToAccount())) {
            throw new InvalidTransactionException("Source and destination account numbers cannot be identical");
        }

        // 1. Check Sender Account
        Account senderAccount = accountRepository.findByAccountNumber(request.getFromAccount())
                .orElseThrow(() -> new AccountNotFoundException("Sender account not found: " + request.getFromAccount()));

        if (senderAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidTransactionException("Sender account is not ACTIVE. Current status: " + senderAccount.getStatus());
        }
        if (!adminBypass && (senderAccount.getCustomer() == null || senderAccount.getCustomer().getUser() == null
                || !currentUserEmail.equalsIgnoreCase(senderAccount.getCustomer().getUser().getEmail()))) {
            throw new UnauthorizedException("You are not authorized to transfer funds from this account");
        }

        // 2. Receiver Account — internal (CoreBank) or external (other bank) transfer
        // Beneficiary must always be registered first, for both cases (skipped for admin bypass).
        if (!adminBypass && !beneficiaryService.isBeneficiaryRegistered(currentUserEmail, request.getToAccount())) {
            throw new InvalidTransactionException("Destination account must be registered as a beneficiary before transfer");
        }

        java.util.Optional<Account> receiverOpt = accountRepository.findByAccountNumber(request.getToAccount());
        boolean external = receiverOpt.isEmpty();
        Account receiverAccount = receiverOpt.orElse(null);

        if (!external && receiverAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidTransactionException("Receiver account is not ACTIVE. Current status: " + receiverAccount.getStatus());
        }

        // 3. Check Balance
        if (senderAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient account balance. Available: ₹" + senderAccount.getBalance() + ", Requested: ₹" + request.getAmount());
        }
        if (!external && maximumBalance != null && receiverAccount.getBalance().add(request.getAmount()).compareTo(maximumBalance) > 0) {
            throw new InvalidTransactionException("Transfer would exceed the recipient account maximum balance of ₹" + maximumBalance);
        }

        // 4. Debit sender; credit receiver only for internal transfers.
        // External transfers leave CoreBank immediately (inter-bank settlement).
        senderAccount.setBalance(senderAccount.getBalance().subtract(request.getAmount()));
        accountRepository.save(senderAccount);

        if (!external) {
            receiverAccount.setBalance(receiverAccount.getBalance().add(request.getAmount()));
            accountRepository.save(receiverAccount);
        }

        // 5. Save Transaction Record
        String refNo = ReferenceNumberGenerator.transferReference();
        Transaction transaction = Transaction.builder()
                .fromAccount(senderAccount.getAccountNumber())
                .toAccount(request.getToAccount())
                .amount(request.getAmount())
                .transactionType(external ? TransactionType.EXTERNAL : TransactionType.TRANSFER)
                .status(TransactionStatus.SUCCESS)
                .referenceNumber(refNo)
                .remarks(request.getRemarks() != null ? request.getRemarks() : (external ? "External fund transfer" : "Fund transfer"))
                .build();

        Transaction savedTx = transactionRepository.save(transaction);

        // 6. Create Audit Log
        Long userId = senderAccount.getCustomer() != null && senderAccount.getCustomer().getUser() != null
                ? senderAccount.getCustomer().getUser().getId() : null;
        auditService.logAction(userId, "FUND_TRANSFER_SUCCESS: Ref " + refNo + ", Amount ₹" + request.getAmount() + (external ? " (EXTERNAL)" : ""), ipAddress);

        // 7. Send Notifications (receiver notified only for internal transfers)
        if (senderAccount.getCustomer() != null) {
            notificationService.createNotification(
                    senderAccount.getCustomer(),
                    external ? "External Transfer Debited" : "Fund Transfer Debited",
                    "Amount of ₹" + request.getAmount() + " transferred to Account " + request.getToAccount() + ". Ref: " + refNo
            );
        }

        if (!external && receiverAccount.getCustomer() != null) {
            notificationService.createNotification(
                    receiverAccount.getCustomer(),
                    "Fund Transfer Credited",
                    "Amount of ₹" + request.getAmount() + " credited from Account " + senderAccount.getAccountNumber() + ". Ref: " + refNo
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
