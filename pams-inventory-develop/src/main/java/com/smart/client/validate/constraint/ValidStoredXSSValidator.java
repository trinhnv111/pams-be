package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import com.smart.client.validate.annotation.ValidStoredXSS;

public class ValidStoredXSSValidator implements ConstraintValidator<ValidStoredXSS, String> {


    @Override
    public void initialize(ValidStoredXSS constraintAnnotation) {
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return Jsoup.isValid(value, Safelist.none());
    }
}