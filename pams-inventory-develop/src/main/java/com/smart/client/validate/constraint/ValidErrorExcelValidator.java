package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import com.smart.client.validate.annotation.ValidErrorExcel;

@Slf4j
public class ValidErrorExcelValidator implements ConstraintValidator<ValidErrorExcel, String> {


    @Override
    public void initialize(ValidErrorExcel constraintAnnotation) {
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (StringUtils.isBlank(value)) {
            return true;
        }
        if ("#REF!".equals(value) || "#VALUE!".equals(value)) {
            log.warn("Found #REF! value, converting to null");
            return false;
        }
        return true;
    }
}