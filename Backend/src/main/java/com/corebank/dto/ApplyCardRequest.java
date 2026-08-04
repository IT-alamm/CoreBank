package com.corebank.dto;

import com.corebank.entity.enums.CardType;
import com.corebank.validation.AccountNumber;
import jakarta.validation.constraints.NotBlank;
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
public class ApplyCardRequest {

    @NotBlank(message = "Account number is required")
    @AccountNumber
    private String accountNumber;

    @NotNull(message = "Card type is required")
    private CardType cardType;

    @Positive(message = "Daily limit must be positive")
    private BigDecimal dailyLimit;
}
