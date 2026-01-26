package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import com.smart.client.validate.annotation.ValidTypeFile;

import java.util.Arrays;
import java.util.List;

@Slf4j
public class TypeFileConstraint implements ConstraintValidator<ValidTypeFile, List<MultipartFile>> {
    private String[] types;
    private long maxSize;
    private int maxLength;

    @Override
    public void initialize(final ValidTypeFile constraintAnnotation) {
        types = constraintAnnotation.types();
        maxSize = constraintAnnotation.maxSize() * 1024L * 1024L;
        maxLength = constraintAnnotation.maxLength();
    }

    @Override
    public boolean isValid(List<MultipartFile> lsFile, ConstraintValidatorContext constraintValidatorContext) {
        if (lsFile == null) return true;
        if (lsFile.size() > maxLength) {
            return false;
        }

        for (MultipartFile multipartFile : lsFile) {
            var fileType = multipartFile.getContentType();
            var fileName = multipartFile.getOriginalFilename();
            var list = Arrays.stream(types).map(String::toUpperCase).toList();
            var fileTypeName = getFileExtension(fileName);
            log.info("type upload file {}, fileTypeName {} and list type {}", fileType, fileTypeName, list);
            if (StringUtils.isBlank(fileTypeName) || !list.contains(fileTypeName.toUpperCase())) {
                log.error("ERROR get fileType of fileName");
                return false;
            }
            if (multipartFile.getSize() > maxSize) {
                return false;
            }
        }

        return true;

    }

    public static String getFileExtension(String fileName) {
        if (StringUtils.isBlank(fileName)) {
            return StringUtils.EMPTY;
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return StringUtils.EMPTY;
        }
        return "application/" + fileName.substring(lastDotIndex + 1);
    }
}
