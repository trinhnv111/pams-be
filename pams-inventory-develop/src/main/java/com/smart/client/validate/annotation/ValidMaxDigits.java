package com.smart.client.validate.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import com.smart.client.validate.constraint.MaxDigitsConstraint;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = MaxDigitsConstraint.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidMaxDigits {
    String message() default "Invalid dataType";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    int maxSize() default 1; // default is 1

}
