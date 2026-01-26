package com.smart.client.validate.annotation;


import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import com.smart.client.validate.constraint.NumberConstraint;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = NumberConstraint.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidLong {
    String message() default "Invalid number";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    String[] lsValue() default {};

}
