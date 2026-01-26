package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import com.smart.client.validate.annotation.ValidMaxDigits;

public class MaxDigitsConstraint implements ConstraintValidator<ValidMaxDigits, Long> {
    private long maxSize;

    @Override
    public void initialize(final ValidMaxDigits constraintAnnotation) {
        maxSize = constraintAnnotation.maxSize();
    }

    @Override
    public boolean isValid(Long value, ConstraintValidatorContext constraintValidatorContext) {
        long maxAllowedValue = (long) Math.pow(10, maxSize) - 1;
        long minAllowedValue = 0;
        return value >= minAllowedValue && value <= maxAllowedValue;
    }
}