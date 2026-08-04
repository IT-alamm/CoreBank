package com.corebank.dto;

import com.corebank.entity.enums.LoanStatus;
import com.corebank.entity.enums.LoanType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanDto {
    private Long loanId;
    private Long customerId;
    private String customerName;
    private LoanType loanType;
    private BigDecimal amount;
    private Double interest;
    private Integer duration;
    private BigDecimal emi;
    private LoanStatus status;
    private String approvedBy;
    private LocalDateTime createdAt;
}
