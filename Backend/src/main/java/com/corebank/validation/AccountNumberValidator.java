package com.corebank.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class AccountNumberValidator implements ConstraintValidator<AccountNumber, String> {

    private static final Pattern ACCOUNT_PATTERN = Pattern.compile("^[0-9]{5,18}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true;
        }
        return ACCOUNT_PATTERN.matcher(value.trim()).matches();
    }
}
