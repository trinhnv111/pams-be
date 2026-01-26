package com.smart.client.validate.annotation;

import com.smart.client.validate.constraint.UniquePairConstraint;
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
@Constraint(validatedBy = UniquePairConstraint.class)
public @interface UniquePair {
    String message() default "List contains duplicate pairs of fields";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    String[] fields() default {};
}