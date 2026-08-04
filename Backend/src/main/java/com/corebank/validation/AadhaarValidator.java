package com.corebank.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class AadhaarValidator implements ConstraintValidator<Aadhaar, String> {

    private static final Pattern AADHAAR_PATTERN = Pattern.compile("^[0-9]{12}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true;
        }
        return AADHAAR_PATTERN.matcher(value.trim()).matches();
    }
}
