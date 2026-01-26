package com.smart.client.validate.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import com.smart.client.validate.constraint.SizeFileConstraint;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = SizeFileConstraint.class)
@Target({ElementType.METHOD, ElementType.FIELD, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidSizeFile {
    String message() default "Invalid size file";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    int maxSize() default 1 ; // default size is 1MB
}
