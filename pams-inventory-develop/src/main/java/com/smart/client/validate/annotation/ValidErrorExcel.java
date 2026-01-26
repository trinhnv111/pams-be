package com.smart.client.validate.annotation;

import com.smart.client.validate.constraint.ValidErrorExcelValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = ValidErrorExcelValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidErrorExcel {

    String message() default "Bản ghi lỗi";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}