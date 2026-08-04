package com.corebank.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = IfscValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface IFSC {
    String message() default "Invalid IFSC code format. Must be 4 uppercase letters, 0, followed by 6 alphanumeric characters (e.g. HDFC0001234)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
