package com.smart.client.validate.constraint;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanWrapperImpl;
import com.smart.client.validate.annotation.CombinedNotBlank;


public class CombinedNotBlankConstraint implements ConstraintValidator<CombinedNotBlank, Object> {
    private String[] fields;
    private String message;

    @Override
    public void initialize(final CombinedNotBlank combinedNotNull) {
        fields = combinedNotNull.fields();
        message = combinedNotNull.message();
    }

    @Override
    public boolean isValid(final Object value, final ConstraintValidatorContext context) {
        final BeanWrapperImpl beanWrapper = new BeanWrapperImpl(value);
        int i = 0;
        if (fields != null && fields.length != 0) {
            String field = fields[0];
            for (final String f : fields) {
                final Object fieldValue = beanWrapper.getPropertyValue(f);
                if (fieldValue == null || StringUtils.isBlank(fieldValue.toString()) || fieldValue.toString().equals("[]")) {
                    i++;
                    field = f;
                }
            }
            if (i == fields.length) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(message).addPropertyNode(field).addConstraintViolation();
                return false;
            }
        }
        return true;
    }
}