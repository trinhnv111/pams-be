package com.smart.client.exceptions;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import com.smart.client.i18n.I18n;

@Getter
@Slf4j
public enum Errors implements AbstractError {
    BAD_REQUEST(1, "common.error.bad.request", HttpStatus.BAD_REQUEST),
    UNAUTHORIZED(2, "common.error.unauthorized", HttpStatus.UNAUTHORIZED),
    FORBIDDEN(3, I18n.COMMON_ERROR_FORBIDDEN, HttpStatus.FORBIDDEN),
    NOT_FOUND(4, "common.error.not.found", HttpStatus.NOT_FOUND),
    METHOD_NOT_ALLOWED(5, "common.error.method.not.allow", HttpStatus.METHOD_NOT_ALLOWED),
    DATA_INTEGRITY_VIOLATION(6, "common.error.data.violation", HttpStatus.CONFLICT),
    MISSING_REQUEST_PARAMETER(7, "common.error.missing.parameter", HttpStatus.BAD_REQUEST),
    UNSUPPORTED_MEDIA_TYPE(8, "common.error.un.support.media.type", HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    MEDIA_TYPE_NOT_ACCEPTABLE(9, "common.error.media.type.not.acceptable", HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    ARGUMENT_TYPE_MISMATCH(10, "common.error.argument.type.miss.match", HttpStatus.BAD_REQUEST),
    ARGUMENT_NOT_VALID(11, "common.error.argument.not.valid", HttpStatus.BAD_REQUEST),
    ENTITY_NOT_FOUND(12, "common.error.entity.not.found", HttpStatus.NOT_FOUND),
    INTERNAL_SERVER_ERROR(13, I18n.COMMON_ERROR_SERVER_ERROR, HttpStatus.INTERNAL_SERVER_ERROR),
    ACCESS_TOKEN_INVALID(14, "common.error.access.token.invalid", HttpStatus.UNAUTHORIZED),
    ACCESS_TOKEN_EXPIRED(15, "common.error.access.token.expired", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_INVALID(16, "common.error.refresh.token.invalid", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_EXPIRED(17, "common.error.refresh.token.expired", HttpStatus.UNAUTHORIZED),
    EXECUTE_THIRTY_SERVICE_ERROR(18, "%s", HttpStatus.INTERNAL_SERVER_ERROR),
    APPLICATION_ERROR(19, "%s", HttpStatus.INTERNAL_SERVER_ERROR),
    CLIENT_DOES_NOT_EXIST(20, "%s", HttpStatus.INTERNAL_SERVER_ERROR),
    CLIENT_ID_NOT_FOUND(21, "%s", HttpStatus.INTERNAL_SERVER_ERROR),
    FUNCTION_ALREADY_EXIST(22, "%s", HttpStatus.BAD_REQUEST),
    FUNCTION_ALREADY_EXIST_REFERENCE(23, "%s", HttpStatus.BAD_REQUEST),
    FUNCTION_DOES_NOT_EXIST(24, "%s", HttpStatus.BAD_REQUEST),
    RECORD_ALREADY_EXIST(25, "%s", HttpStatus.BAD_REQUEST),
    RECORD_ALREADY_EXIST_REFERENCE(26, "%s", HttpStatus.BAD_REQUEST),
    RECORD_DEACTIVATED(27, "%s", HttpStatus.BAD_REQUEST),
    RECORD_DOES_NOT_EXIST(28, "%s", HttpStatus.BAD_REQUEST),
    VALIDATE_FORM_EXCEPTION(29, "%s", HttpStatus.BAD_REQUEST),
    ERROR_IMPORT_EXCEPTION(31, I18n.getMessage("error.read.file.excel"), HttpStatus.BAD_REQUEST),
    VALIDATE_DUPLICATE_EXCEPTION(97, I18n.COMMON_ERROR_DATA_VALIDATE, HttpStatus.BAD_REQUEST),
    VALIDATE_EXCEPTION(98, I18n.COMMON_ERROR_DATA_VALIDATE, HttpStatus.BAD_REQUEST),
    APPLICATION_EXCEPTION(99, "%s", HttpStatus.BAD_REQUEST),
    FILE_FORMAT_INVALID(1000, "%s", HttpStatus.BAD_REQUEST);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    Errors(int code, String message, HttpStatus httpStatus) {
        this.httpStatus = httpStatus;
        this.code = code;
        this.message = message;
    }

    public static Errors of(Exception ex) {
        try {
            return mapExceptionToError(ex);
        } catch (Exception e) {
            log.error("Error not defined", e);
            return INTERNAL_SERVER_ERROR;
        }
    }

    private static Errors mapExceptionToError(Exception ex) {
        String classError = ex.getClass().getSimpleName();
        return switch (classError) {
            case "ForbiddenException" -> FORBIDDEN;
            case "ClientDoesNotExistException" -> CLIENT_DOES_NOT_EXIST;
            case "ClientIdNotFound" -> CLIENT_ID_NOT_FOUND;
            case "FunctionAlreadyExistException" -> FUNCTION_ALREADY_EXIST;
            case "FunctionAlreadyExistReferenceException" -> FUNCTION_ALREADY_EXIST_REFERENCE;
            case "FunctionDoesNotExistException" -> FUNCTION_DOES_NOT_EXIST;
            case "RecordAlreadyExistException" -> RECORD_ALREADY_EXIST;
            case "RecordAlreadyExistReferenceException" -> RECORD_ALREADY_EXIST_REFERENCE;
            case "RecordDeactivatedException" -> RECORD_DEACTIVATED;
            case "RecordDoesNotExistException" -> RECORD_DOES_NOT_EXIST;
            case "ValidateFormException" -> VALIDATE_FORM_EXCEPTION;
            case "FileFormatInvalid" -> FILE_FORMAT_INVALID;
            case "ThirdPartyServiceException" -> EXECUTE_THIRTY_SERVICE_ERROR;
            case "ApplicationException" -> APPLICATION_EXCEPTION;
            case "ValidateException" -> VALIDATE_EXCEPTION;
            case "ValidateDuplicateException" -> VALIDATE_DUPLICATE_EXCEPTION;
            case "ErrorImportException" -> ERROR_IMPORT_EXCEPTION;
            default -> INTERNAL_SERVER_ERROR;
        };
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return I18n.getMessage(message);
    }

    @Override
    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

}
