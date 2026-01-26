package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import com.smart.client.validate.annotation.ValidFlagStatus;

public class FlagStatusConstraint implements ConstraintValidator<ValidFlagStatus, Long> {

    @Override
    public void initialize(ValidFlagStatus constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }


    @Override
    public boolean isValid(Long s, ConstraintValidatorContext constraintValidatorContext) {
        return (s == null || s == 1L || s == 0L);
    }
}