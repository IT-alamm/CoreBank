package com.corebank.dto;

import com.corebank.entity.enums.AccountType;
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
public class CreateAccountRequest {

    private Long customerId; // Optional if created by customer themselves (inferred from JWT)

    @NotNull(message = "Account type is required")
    private AccountType accountType;

    @NotNull(message = "Initial deposit amount is required")
    @Positive(message = "Initial deposit must be greater than zero")
    private BigDecimal initialDeposit;

    private String currency; // Defaults to USD or INR
}
