package com.smart.client.validate.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import com.smart.client.validate.constraint.TypeFileConstraint;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = TypeFileConstraint.class)
@Target({ElementType.METHOD, ElementType.FIELD, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTypeFile {
    String message() default "Invalid type file";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    String[] types() default {};

    int maxSize() default 1 ; // default size is 1MB

    int maxLength() default 1 ; // default number is 1
}
