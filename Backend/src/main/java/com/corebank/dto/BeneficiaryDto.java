package com.corebank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiaryDto {
    private Long beneficiaryId;
    private Long customerId;
    private String beneficiaryAccount;
    private String bankName;
    private String ifsc;
    private String nickname;
}
