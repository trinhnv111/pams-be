package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanWrapperImpl;
import com.smart.client.validate.annotation.UniquePair;


public class UniquePairConstraint implements ConstraintValidator<UniquePair, Object> {
    private String[] fields;
    private String message;

    @Override
    public void initialize(final UniquePair uniquePair) {
        fields = uniquePair.fields();
        message = uniquePair.message();
    }

    @Override
    public boolean isValid(final Object value, final ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        final BeanWrapperImpl beanWrapper = new BeanWrapperImpl(value);
        Object field1Value = beanWrapper.getPropertyValue(fields[0]);
        Object field2Value = beanWrapper.getPropertyValue(fields[1]);
        if (field1Value == null || field2Value == null) {
            return true;
        }
        if (field1Value.equals(field2Value)) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(message).addPropertyNode(fields[0]).addConstraintViolation();
            return false;
        }
        return true;
    }
}