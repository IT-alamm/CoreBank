package com.corebank.mapper;

import com.corebank.dto.*;
import com.corebank.entity.*;
import org.springframework.stereotype.Component;

@Component
public class BankMapper {

    public CustomerDto toCustomerDto(Customer customer) {
        if (customer == null) return null;
        return CustomerDto.builder()
                .customerId(customer.getCustomerId())
                .userId(customer.getUser() != null ? customer.getUser().getId() : null)
                .name(customer.getUser() != null ? customer.getUser().getName() : null)
                .email(customer.getUser() != null ? customer.getUser().getEmail() : null)
                .mobile(customer.getUser() != null ? customer.getUser().getMobile() : null)
                .aadhaar(customer.getAadhaar())
                .pan(customer.getPan())
                .dob(customer.getDob())
                .address(customer.getAddress())
                .kycStatus(customer.getKycStatus())
                .build();
    }

    public AccountDto toAccountDto(Account account) {
        if (account == null) return null;
        return AccountDto.builder()
                .accountId(account.getAccountId())
                .customerId(account.getCustomer() != null ? account.getCustomer().getCustomerId() : null)
                .customerName(account.getCustomer() != null && account.getCustomer().getUser() != null ? account.getCustomer().getUser().getName() : null)
                .accountNumber(account.getAccountNumber())
                .accountType(account.getAccountType())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .status(account.getStatus())
                .createdAt(account.getCreatedAt())
                .build();
    }

    public TransactionDto toTransactionDto(Transaction transaction) {
        if (transaction == null) return null;
        return TransactionDto.builder()
                .transactionId(transaction.getTransactionId())
                .fromAccount(transaction.getFromAccount())
                .toAccount(transaction.getToAccount())
                .amount(transaction.getAmount())
                .transactionType(transaction.getTransactionType())
                .status(transaction.getStatus())
                .referenceNumber(transaction.getReferenceNumber())
                .remarks(transaction.getRemarks())
                .createdAt(transaction.getCreatedAt())
                .build();
    }

    public CardDto toCardDto(Card card) {
        if (card == null) return null;
        return CardDto.builder()
                .cardId(card.getCardId())
                .accountNumber(card.getAccount() != null ? card.getAccount().getAccountNumber() : null)
                .cardNumber(card.getCardNumber())
                .cardType(card.getCardType())
                .expiry(card.getExpiry())
                .status(card.getStatus())
                .dailyLimit(card.getDailyLimit())
                .build();
    }

    public LoanDto toLoanDto(Loan loan) {
        if (loan == null) return null;
        return LoanDto.builder()
                .loanId(loan.getLoanId())
                .customerId(loan.getCustomer() != null ? loan.getCustomer().getCustomerId() : null)
                .customerName(loan.getCustomer() != null && loan.getCustomer().getUser() != null ? loan.getCustomer().getUser().getName() : null)
                .loanType(loan.getLoanType())
                .amount(loan.getAmount())
                .interest(loan.getInterest())
                .duration(loan.getDuration())
                .emi(loan.getEmi())
                .status(loan.getStatus())
                .approvedBy(loan.getApprovedBy())
                .createdAt(loan.getCreatedAt())
                .build();
    }

    public BeneficiaryDto toBeneficiaryDto(Beneficiary beneficiary) {
        if (beneficiary == null) return null;
        return BeneficiaryDto.builder()
                .beneficiaryId(beneficiary.getBeneficiaryId())
                .customerId(beneficiary.getCustomer() != null ? beneficiary.getCustomer().getCustomerId() : null)
                .beneficiaryAccount(beneficiary.getBeneficiaryAccount())
                .bankName(beneficiary.getBankName())
                .ifsc(beneficiary.getIfsc())
                .nickname(beneficiary.getNickname())
                .build();
    }

    public NotificationDto toNotificationDto(Notification notification) {
        if (notification == null) return null;
        return NotificationDto.builder()
                .notificationId(notification.getNotificationId())
                .customerId(notification.getCustomer() != null ? notification.getCustomer().getCustomerId() : null)
                .title(notification.getTitle())
                .message(notification.getMessage())
                .status(notification.getStatus())
                .createdAt(notification.getCreatedAt())
                .build();
    }

    public AuditLogDto toAuditLogDto(AuditLog log) {
        if (log == null) return null;
        return AuditLogDto.builder()
                .auditId(log.getAuditId())
                .userId(log.getUserId())
                .action(log.getAction())
                .ipAddress(log.getIpAddress())
                .createdAt(log.getCreatedAt())
                .build();
    }
}
