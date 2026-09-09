package com.corebank.controller;

import com.corebank.dto.*;
import com.corebank.service.AdminDashboardService;
import com.corebank.service.TransferService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;
    private final TransferService transferService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getDashboardStats() {
        DashboardStatsDto stats = adminDashboardService.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.success("Admin dashboard statistics retrieved successfully", stats));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<CustomerDto>>> getAllUsers() {
        List<CustomerDto> users = adminDashboardService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("All users retrieved successfully", users));
    }

    @GetMapping("/accounts")
    public ResponseEntity<ApiResponse<List<AccountDto>>> getAllAccounts() {
        List<AccountDto> accounts = adminDashboardService.getAllAccounts();
        return ResponseEntity.ok(ApiResponse.success("All accounts retrieved successfully", accounts));
    }

    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<List<TransactionDto>>> getAllTransactions() {
        List<TransactionDto> transactions = adminDashboardService.getAllTransactions();
        return ResponseEntity.ok(ApiResponse.success("All transactions retrieved successfully", transactions));
    }

    @GetMapping("/loans")
    public ResponseEntity<ApiResponse<List<LoanDto>>> getAllLoans() {
        List<LoanDto> loans = adminDashboardService.getAllLoans();
        return ResponseEntity.ok(ApiResponse.success("All loans retrieved successfully", loans));
    }

    @GetMapping("/cards")
    public ResponseEntity<ApiResponse<List<CardDto>>> getAllCards() {
        List<CardDto> cards = adminDashboardService.getAllCards();
        return ResponseEntity.ok(ApiResponse.success("All cards retrieved successfully", cards));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse<List<AuditLogDto>>> getAllAuditLogs() {
        List<AuditLogDto> logs = adminDashboardService.getAllAuditLogs();
        return ResponseEntity.ok(ApiResponse.success("All audit logs retrieved successfully", logs));
    }

    @PostMapping("/transfers")
    public ResponseEntity<ApiResponse<TransferResponse>> adminTransfer(
            @Valid @RequestBody TransferRequest request,
            Authentication authentication,
            HttpServletRequest httpServletRequest
    ) {
        TransferResponse response = transferService.adminTransfer(
                request, authentication.getName(), httpServletRequest.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.success("Admin transfer completed successfully", response));
    }
}
