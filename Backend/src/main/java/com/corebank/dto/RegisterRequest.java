package com.corebank.dto;

import com.corebank.entity.enums.Role;
import com.corebank.validation.Aadhaar;
import com.corebank.validation.PAN;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must be 10 digits")
    private String mobile;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;

    private Role role; // Optional, defaults to CUSTOMER

    // Customer specific details (required if role is CUSTOMER or default)
    @Aadhaar
    private String aadhaar;

    @PAN
    private String pan;

    private LocalDate dob;

    private String address;
}
