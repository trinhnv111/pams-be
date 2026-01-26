package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.validate.annotation.ValidSizeFile;

@Slf4j
public class SizeFileConstraint implements ConstraintValidator<ValidSizeFile, MultipartFile> {
    private long maxSize;

    @Override
    public void initialize(final ValidSizeFile constraintAnnotation) {
        maxSize = constraintAnnotation.maxSize() * 1024L * 1024L;
    }

    @Override
    public boolean isValid(MultipartFile multipartFile, ConstraintValidatorContext constraintValidatorContext) {
        try {
            return multipartFile.getSize() <= maxSize;
        } catch (Exception e) {
            log.error("Error validate size file {} {}", e, e.getMessage());
            return false;
        }
    }
}
