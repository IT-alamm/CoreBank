package com.corebank.dto;

import com.corebank.validation.AccountNumber;
import com.corebank.validation.IFSC;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddBeneficiaryRequest {

    @NotBlank(message = "Beneficiary account is required")
    @AccountNumber
    private String beneficiaryAccount;

    @NotBlank(message = "Bank name is required")
    private String bankName;

    @NotBlank(message = "IFSC code is required")
    @IFSC
    private String ifsc;

    @NotBlank(message = "Nickname is required")
    private String nickname;
}
