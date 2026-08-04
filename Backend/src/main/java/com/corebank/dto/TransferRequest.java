package com.corebank.dto;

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
public class TransferRequest {

    @NotBlank(message = "Sender account number (fromAccount) is required")
    @AccountNumber
    private String fromAccount;

    @NotBlank(message = "Receiver account number (toAccount) is required")
    @AccountNumber
    private String toAccount;

    @NotNull(message = "Amount is required")
    @Positive(message = "Transfer amount must be positive")
    private BigDecimal amount;

    private String remarks;
}
