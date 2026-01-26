package com.smart.client.validate.annotation;

import com.smart.client.validate.constraint.CombinedNotBlankConstraint;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Retention(RUNTIME)
@Target({ElementType.TYPE})
@Documented
@Constraint(validatedBy = CombinedNotBlankConstraint.class)
public @interface CombinedNotBlank {
    String message() default "Exactly one of the fields must be set and the other must be null or empty";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    String[] fields() default {};
}