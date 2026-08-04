package com.corebank.service;

import com.corebank.dto.*;

import java.util.List;

public interface AdminDashboardService {
    DashboardStatsDto getDashboardStats();
    List<CustomerDto> getAllUsers();
    List<AccountDto> getAllAccounts();
    List<TransactionDto> getAllTransactions();
    List<LoanDto> getAllLoans();
    List<CardDto> getAllCards();
    List<AuditLogDto> getAllAuditLogs();
}
