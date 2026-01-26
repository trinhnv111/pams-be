package com.smart.client.validate.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import com.smart.client.validate.constraint.ValidVersionConstraint;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidVersionConstraint.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidVersion {
    String message() default "Invalid version app";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
