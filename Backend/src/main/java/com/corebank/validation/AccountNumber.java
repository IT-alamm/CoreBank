package com.corebank.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = AccountNumberValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface AccountNumber {
    String message() default "Invalid Account Number format. Must be numeric between 5 and 18 digits";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
