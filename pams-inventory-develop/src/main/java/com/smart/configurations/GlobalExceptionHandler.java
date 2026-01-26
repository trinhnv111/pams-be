package com.smart.configurations;

import com.smart.client.exceptions.Errors;
import com.smart.client.exceptions.ValidateDuplicateException;
import com.smart.client.exceptions.ValidateException;
import com.smart.client.i18n.I18n;
import com.smart.client.utils.JsonUtil;
import com.smart.client.utils.ResponseUtils;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;
//import com.smart.client.exceptions.Errors;
//import com.smart.client.exceptions.ValidateDuplicateException;
//import com.smart.client.exceptions.ValidateException;
//import com.smart.client.i18n.I18n;
//import com.smart.client.utils.JsonUtil;
//import com.smart.common.utils.ResponseUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(Exception.class)
    protected ResponseEntity<Object> handleAllException(Exception ex) {
        log.error("Error Exception: {}", ex.getMessage(), ex);
        return this.handleError(Errors.of(ex), ex);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> handleAuthenticationException(AuthenticationException ex) {
        log.error("Error AuthenticationException: {}", ex.getMessage(), ex);
        return this.handleError(Errors.of(ex), ex);
    }

    @ExceptionHandler(ValidateException.class)
    public ResponseEntity<Object> handleAuthenticationException(ValidateException ex) {
        log.error("Error ValidateException: {}", ex.getMessage(), ex);
        return this.handleErrorBody(Errors.of(ex), ex);
    }

    @ExceptionHandler(ValidateDuplicateException.class)
    public ResponseEntity<Object> handleValidateDuplicateException(ValidateDuplicateException ex) {
        log.error("Error ValidateDuplicateException: {}", ex.getMessage(), ex);
        return this.handleErrorBody(Errors.of(ex), ex);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolationException(ConstraintViolationException ex) {
        log.error("Invalid request exception occurred {}", ex.getMessage(), ex);
        return this.handleError(Errors.ARGUMENT_NOT_VALID, getSubErrors(ex), ex);
    }

    @Override
    protected ResponseEntity<Object> handleNoResourceFoundException(NoResourceFoundException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return this.handleError(Errors.NOT_FOUND, ex);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        log.error("Error Exception handleMethodArgumentNotValid: {}", ex.getMessage(), ex);
        return this.handleError(Errors.ARGUMENT_NOT_VALID, this.getSubErrors(ex), ex);
    }

    private ResponseEntity<Object> handleError(Errors commonError, Exception ex) {
        return this.handleError(commonError, null, ex);
    }

    private ResponseEntity<Object> handleError(Errors commonError, List<SubError> subErrors, Exception ex) {
        String message = commonError.getMessage();
        if (ex.getMessage() != null) {
            message = String.format(message, ex.getMessage());
        }
        int code = commonError.getCode();
        HttpStatus httpStatus = commonError.getHttpStatus();
        return ResponseUtils.error(code, message, subErrors, httpStatus);
    }

    private ResponseEntity<Object> handleErrorBody(Errors commonError, Exception ex) {
        String message = commonError.getMessage();
        Object body = null;
        if (ex.getMessage() != null) {
            body = JsonUtil.fromJson(ex.getMessage(), Object.class);
        }
        int code = commonError.getCode();
        HttpStatus httpStatus = commonError.getHttpStatus();
        return ResponseUtils.error(code, message, body, httpStatus);
    }

    private List<SubError> getSubErrors(MethodArgumentNotValidException e) {
        List<SubError> subErrors = new ArrayList<>();
        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        for (FieldError fieldError : fieldErrors) {
            SubError subError = new SubError(fieldError.getField(), Objects.equals(fieldError.getCode(), "ValidTypeFile") ? null : fieldError.getRejectedValue(),
                    I18n.getMessage(fieldError.getDefaultMessage()));
            subErrors.add(subError);
        }
        return subErrors;
    }

    private List<SubError> getSubErrors(ConstraintViolationException ex) {
        List<SubError> subErrors = new ArrayList<>();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            SubError subError = new SubError(String.valueOf(violation.getPropertyPath() == null ? StringUtils.EMPTY : violation.getPropertyPath()),
                    violation.getInvalidValue(),
                    I18n.getMessage(violation.getMessage()));
            subErrors.add(subError);
        }
        return subErrors;
    }

    public record SubError(String fieldName, Object fieldValue, String message) {
    }
}
