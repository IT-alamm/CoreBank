package com.corebank.dto;

import com.corebank.entity.enums.KycStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDto {
    private Long customerId;
    private Long userId;
    private String name;
    private String email;
    private String mobile;
    private String aadhaar;
    private String pan;
    private LocalDate dob;
    private String address;
    private KycStatus kycStatus;
}
