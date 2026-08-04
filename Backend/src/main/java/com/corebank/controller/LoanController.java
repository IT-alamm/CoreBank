package com.corebank.controller;

import com.corebank.dto.*;
import com.corebank.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping("/apply")
    public ResponseEntity<ApiResponse<LoanDto>> applyLoan(
            @Valid @RequestBody ApplyLoanRequest request,
            Authentication authentication
    ) {
        LoanDto loan = loanService.applyLoan(request, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Loan application submitted successfully", loan));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<LoanDto>>> getMyLoans(Authentication authentication) {
        List<LoanDto> loans = loanService.getMyLoans(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("User loans retrieved successfully", loans));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LoanDto>> getLoanById(@PathVariable Long id) {
        LoanDto loan = loanService.getLoanById(id);
        return ResponseEntity.ok(ApiResponse.success("Loan details retrieved successfully", loan));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<LoanDto>>> getAllLoans() {
        List<LoanDto> loans = loanService.getAllLoans();
        return ResponseEntity.ok(ApiResponse.success("All loans retrieved successfully", loans));
    }

    @PostMapping("/pay-emi")
    public ResponseEntity<ApiResponse<LoanDto>> payEmi(
            @Valid @RequestBody PayEmiRequest request,
            Authentication authentication
    ) {
        LoanDto loan = loanService.payEmi(request, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("EMI payment processed successfully", loan));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<LoanDto>> approveLoan(@PathVariable Long id, Authentication authentication) {
        LoanDto loan = loanService.approveLoan(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Loan approved successfully", loan));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<LoanDto>> rejectLoan(@PathVariable Long id, Authentication authentication) {
        LoanDto loan = loanService.rejectLoan(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Loan rejected successfully", loan));
    }

    @GetMapping("/calculate-emi")
    public ResponseEntity<ApiResponse<BigDecimal>> calculateEmi(
            @RequestParam BigDecimal amount,
            @RequestParam Double interestRate,
            @RequestParam Integer durationMonths
    ) {
        BigDecimal emi = loanService.calculateEmi(amount, interestRate, durationMonths);
        return ResponseEntity.ok(ApiResponse.success("Calculated EMI amount", emi));
    }
}
