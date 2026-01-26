package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import com.smart.client.validate.annotation.ValidInteger;

import java.util.Arrays;

public class ValidIntegerConstraint implements ConstraintValidator<ValidInteger, Integer> {
    private String[] lsValue;

    @Override
    public void initialize(ValidInteger constraintAnnotation) {
        lsValue = constraintAnnotation.lsValue();
        ConstraintValidator.super.initialize(constraintAnnotation);
    }


    @Override
    public boolean isValid(Integer s, ConstraintValidatorContext constraintValidatorContext) {
        if (s == null) return true;
        var list = Arrays.stream(lsValue).map(Integer::parseInt).filter(integer -> integer.equals(s)).toList();
        return !list.isEmpty();
    }
}
