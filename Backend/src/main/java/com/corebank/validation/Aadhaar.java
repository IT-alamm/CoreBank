package com.corebank.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = AadhaarValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Aadhaar {
    String message() default "Invalid Aadhaar format. Must be a 12-digit numeric number";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
