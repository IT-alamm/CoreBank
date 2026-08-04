package com.corebank.service;

import com.corebank.dto.*;

import java.math.BigDecimal;
import java.util.List;

public interface LoanService {
    LoanDto applyLoan(ApplyLoanRequest request, String currentUserEmail);
    List<LoanDto> getMyLoans(String currentUserEmail);
    LoanDto getLoanById(Long loanId);
    List<LoanDto> getAllLoans();
    LoanDto approveLoan(Long loanId, String adminEmail);
    LoanDto rejectLoan(Long loanId, String adminEmail);
    LoanDto payEmi(PayEmiRequest request, String currentUserEmail);
    BigDecimal calculateEmi(BigDecimal principal, Double annualInterestRate, Integer durationMonths);
}
