package com.corebank.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardLimitRequest {

    @NotNull(message = "Daily limit is required")
    @Positive(message = "Daily limit must be positive")
    private BigDecimal dailyLimit;
}
