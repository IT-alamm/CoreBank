package com.corebank.dto;

import com.corebank.entity.enums.KycStatus;
import com.corebank.validation.Aadhaar;
import com.corebank.validation.PAN;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerUpdateRequest {

    private String name;

    @Email(message = "Invalid email format")
    private String email;

    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must be 10 digits")
    private String mobile;

    @Aadhaar
    private String aadhaar;

    @PAN
    private String pan;

    private LocalDate dob;
    private String address;
    private KycStatus kycStatus;
}
