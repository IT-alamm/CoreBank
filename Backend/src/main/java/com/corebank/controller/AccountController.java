package com.corebank.controller;

import com.corebank.dto.AccountDto;
import com.corebank.dto.AccountStatusUpdateRequest;
import com.corebank.dto.ApiResponse;
import com.corebank.dto.CreateAccountRequest;
import com.corebank.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping({"", "/open"})
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE') or #request.customerId == null")
    public ResponseEntity<ApiResponse<AccountDto>> createAccount(
            @Valid @RequestBody CreateAccountRequest request,
            Authentication authentication
    ) {
        AccountDto account = accountService.createAccount(request, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Account created successfully", account));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<ApiResponse<List<AccountDto>>> getAllAccounts() {
        List<AccountDto> accounts = accountService.getAllAccounts();
        return ResponseEntity.ok(ApiResponse.success("Accounts retrieved successfully", accounts));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<AccountDto>>> getMyAccounts(Authentication authentication) {
        List<AccountDto> accounts = accountService.getMyAccounts(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("User accounts retrieved successfully", accounts));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AccountDto>> getAccountById(@PathVariable Long id) {
        AccountDto account = accountService.getAccountById(id);
        return ResponseEntity.ok(ApiResponse.success("Account retrieved successfully", account));
    }

    @PutMapping({"/{id}", "/{id}/status"})
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<AccountDto>> updateAccountStatus(
            @PathVariable Long id,
            @Valid @RequestBody AccountStatusUpdateRequest request
    ) {
        AccountDto account = accountService.updateAccountStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success("Account status updated successfully", account));
    }

    @DeleteMapping({"/{id}", "/{id}/close"})
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<Void>> closeAccount(@PathVariable Long id) {
        accountService.closeAccount(id);
        return ResponseEntity.ok(ApiResponse.success("Account closed successfully"));
    }
}
