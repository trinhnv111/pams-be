package com.smart.client.validate.annotation;

import com.smart.client.utils.DateUtils;
import com.smart.client.validate.constraint.DateConstraint;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = DateConstraint.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDate {
    String message() default "Invalid date";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    String format() default DateUtils.FORMAT_DATE_DD_MM_YYYY;
}
