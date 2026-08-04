package com.corebank.service;

import com.corebank.audit.AuditService;
import com.corebank.dto.TransferRequest;
import com.corebank.dto.TransferResponse;
import com.corebank.entity.Account;
import com.corebank.entity.Customer;
import com.corebank.entity.Transaction;
import com.corebank.entity.User;
import com.corebank.entity.enums.AccountStatus;
import com.corebank.entity.enums.AccountType;
import com.corebank.entity.enums.TransactionStatus;
import com.corebank.exception.AccountNotFoundException;
import com.corebank.exception.InsufficientBalanceException;
import com.corebank.exception.InvalidTransactionException;
import com.corebank.repository.AccountRepository;
import com.corebank.repository.TransactionRepository;
import com.corebank.service.impl.TransferServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private AuditService auditService;

    @Mock
    private BeneficiaryService beneficiaryService;

    @InjectMocks
    private TransferServiceImpl transferService;

    private Account senderAccount;
    private Account receiverAccount;

    @BeforeEach
    void setUp() {
        User user1 = User.builder().id(1L).email("john@example.com").build();
        User user2 = User.builder().id(2L).email("jane@example.com").build();

        Customer customer1 = Customer.builder().customerId(10L).user(user1).build();
        Customer customer2 = Customer.builder().customerId(20L).user(user2).build();

        senderAccount = Account.builder()
                .accountId(100L)
                .accountNumber("10001")
                .accountType(AccountType.SAVINGS)
                .balance(new BigDecimal("10000.00"))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .customer(customer1)
                .build();

        receiverAccount = Account.builder()
                .accountId(200L)
                .accountNumber("20001")
                .accountType(AccountType.CURRENT)
                .balance(new BigDecimal("5000.00"))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .customer(customer2)
                .build();
    }

    @Test
    @DisplayName("Should successfully transfer funds between accounts")
    void testTransferSuccess() {
        TransferRequest request = TransferRequest.builder()
                .fromAccount("10001")
                .toAccount("20001")
                .amount(new BigDecimal("2000.00"))
                .remarks("Test transfer")
                .build();

        when(accountRepository.findByAccountNumber("10001")).thenReturn(Optional.of(senderAccount));
        when(accountRepository.findByAccountNumber("20001")).thenReturn(Optional.of(receiverAccount));
        when(beneficiaryService.isBeneficiaryRegistered("john@example.com", "20001")).thenReturn(true);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransferResponse response = transferService.transferFunds(request, "john@example.com", "127.0.0.1");

        assertNotNull(response);
        assertEquals(TransactionStatus.SUCCESS, response.getStatus());
        assertEquals(new BigDecimal("8000.00"), senderAccount.getBalance());
        assertEquals(new BigDecimal("7000.00"), receiverAccount.getBalance());

        verify(notificationService, times(2)).createNotification(any(), any(), any());
        verify(auditService, times(1)).logAction(eq(1L), contains("FUND_TRANSFER_SUCCESS"), eq("127.0.0.1"));
    }

    @Test
    @DisplayName("Should throw InsufficientBalanceException when balance is lower than transfer amount")
    void testTransferInsufficientBalance() {
        TransferRequest request = TransferRequest.builder()
                .fromAccount("10001")
                .toAccount("20001")
                .amount(new BigDecimal("50000.00"))
                .build();

        when(accountRepository.findByAccountNumber("10001")).thenReturn(Optional.of(senderAccount));
        when(accountRepository.findByAccountNumber("20001")).thenReturn(Optional.of(receiverAccount));
        when(beneficiaryService.isBeneficiaryRegistered("john@example.com", "20001")).thenReturn(true);

        assertThrows(InsufficientBalanceException.class, () -> transferService.transferFunds(request, "john@example.com", "127.0.0.1"));
    }

    @Test
    @DisplayName("Should throw AccountNotFoundException when target account does not exist")
    void testTransferAccountNotFound() {
        TransferRequest request = TransferRequest.builder()
                .fromAccount("10001")
                .toAccount("99999")
                .amount(new BigDecimal("1000.00"))
                .build();

        when(accountRepository.findByAccountNumber("10001")).thenReturn(Optional.of(senderAccount));
        when(accountRepository.findByAccountNumber("99999")).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> transferService.transferFunds(request, "john@example.com", "127.0.0.1"));
    }

    @Test
    @DisplayName("Should throw InvalidTransactionException when transferring to the same account")
    void testTransferSameAccount() {
        TransferRequest request = TransferRequest.builder()
                .fromAccount("10001")
                .toAccount("10001")
                .amount(new BigDecimal("1000.00"))
                .build();

        assertThrows(InvalidTransactionException.class, () -> transferService.transferFunds(request, "john@example.com", "127.0.0.1"));
    }

    @Test
    @DisplayName("Should reject a transfer to an unregistered beneficiary")
    void testTransferRequiresRegisteredBeneficiary() {
        TransferRequest request = TransferRequest.builder()
                .fromAccount("10001")
                .toAccount("20001")
                .amount(new BigDecimal("1000.00"))
                .build();

        when(accountRepository.findByAccountNumber("10001")).thenReturn(Optional.of(senderAccount));
        when(accountRepository.findByAccountNumber("20001")).thenReturn(Optional.of(receiverAccount));
        when(beneficiaryService.isBeneficiaryRegistered("john@example.com", "20001")).thenReturn(false);

        assertThrows(InvalidTransactionException.class, () -> transferService.transferFunds(request, "john@example.com", "127.0.0.1"));
        verifyNoInteractions(transactionRepository, notificationService, auditService);
    }
}
