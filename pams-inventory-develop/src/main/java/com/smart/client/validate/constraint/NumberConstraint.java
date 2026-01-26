package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import com.smart.client.validate.annotation.ValidLong;

public class NumberConstraint implements ConstraintValidator<ValidLong, Integer> {
    private String[] lsValue;

    @Override
    public void initialize(ValidLong constraintAnnotation) {
        lsValue = constraintAnnotation.lsValue();
        ConstraintValidator.super.initialize(constraintAnnotation);
    }


    @Override
    public boolean isValid(Integer s, ConstraintValidatorContext constraintValidatorContext) {
        return (s == null || s == 1L || s == 0L);
    }
}