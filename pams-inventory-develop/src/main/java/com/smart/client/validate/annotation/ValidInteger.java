package com.smart.client.validate.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import com.smart.client.validate.constraint.ValidIntegerConstraint;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidIntegerConstraint.class)
@Target({ElementType.TYPE_USE, ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidInteger {
    String message() default "Invalid integer";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    String[] lsValue() default {};

}
