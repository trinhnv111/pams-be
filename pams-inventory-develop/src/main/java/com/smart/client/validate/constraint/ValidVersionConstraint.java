package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import com.smart.client.validate.annotation.ValidVersion;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ValidVersionConstraint implements ConstraintValidator<ValidVersion, String> {

    @Override
    public void initialize(ValidVersion constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    @Override
    public boolean isValid(String version, ConstraintValidatorContext constraintValidatorContext) {
        String regex = "^[1-9]\\.\\d\\.\\d$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(version);
        return matcher.matches();
    }
}
