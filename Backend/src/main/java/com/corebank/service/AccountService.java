package com.corebank.service;

import com.corebank.dto.AccountDto;
import com.corebank.dto.AccountStatusUpdateRequest;
import com.corebank.dto.CreateAccountRequest;

import java.util.List;

public interface AccountService {
    AccountDto createAccount(CreateAccountRequest request, String currentUserEmail);
    List<AccountDto> getAllAccounts();
    AccountDto getAccountById(Long accountId);
    AccountDto getAccountByNumber(String accountNumber);
    List<AccountDto> getAccountsByCustomer(Long customerId);
    List<AccountDto> getMyAccounts(String currentUserEmail);
    AccountDto updateAccountStatus(Long accountId, AccountStatusUpdateRequest request);
    void closeAccount(Long accountId);
}
