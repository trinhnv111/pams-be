package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.extern.slf4j.Slf4j;
import com.smart.client.validate.annotation.ValidDate;

@Slf4j
public class DateConstraint implements ConstraintValidator<ValidDate, String> {

    private String format;

    @Override
    public void initialize(final ValidDate constraintAnnotation) {
        format = constraintAnnotation.format();
    }

    @Override
    public boolean isValid(String string, ConstraintValidatorContext constraintValidatorContext) {
        try {
//            return Utils.convertStringToDate(string, format) != null;
            return true;
        } catch (Exception e) {
            log.error("Error com.smart.client.validate type date {}", e.getMessage());
            return false;
        }
    }
}
