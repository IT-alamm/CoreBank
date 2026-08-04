package com.corebank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {
    private long totalUsers;
    private long totalAccounts;
    private long todaysTransactions;
    private long todaysLoans;
    private long activeCards;
    private BigDecimal totalBalance;
    private long pendingLoans;
    private long blockedCards;
}
