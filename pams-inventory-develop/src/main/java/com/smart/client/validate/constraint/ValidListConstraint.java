package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import com.smart.client.validate.annotation.ValidList;

import java.util.List;

public class ValidListConstraint implements ConstraintValidator<ValidList, List<?>> {
    private long maxSize;
    private long minSize;

    @Override
    public void initialize(final ValidList constraintAnnotation) {
        maxSize = constraintAnnotation.maxSize();
        minSize = constraintAnnotation.minSize();
    }

    @Override
    public boolean isValid(List<?> list, ConstraintValidatorContext context) {
        return list == null || (list.size() >= minSize && list.size() <= maxSize);
    }
}
