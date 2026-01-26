package com.smart.client.validate.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import com.smart.client.validate.constraint.ValidListConstraint;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidListConstraint.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidList {
    String message() default "Invalid list";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    int maxSize() default 1;

    int minSize() default 1;

}
