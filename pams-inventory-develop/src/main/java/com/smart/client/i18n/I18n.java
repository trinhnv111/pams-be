package com.smart.client.i18n;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Slf4j
@Component
public class I18n {

    private static final MessageSource messageSource = MessageSourceConfiguration.messageSource();

    public static final String COMMON_SUCCESSFUL = I18n.getMessage("common.successful");
    public static final String RECORD_NOT_EXITS = I18n.getMessage("record.not.exists");
    public static final String RECORD_EXITS = I18n.getMessage("record.exists");
    public static final String USER_NOT_EXITS = I18n.getMessage("user.not.exists");
    public static final String COMMON_ERROR_FORBIDDEN = I18n.getMessage("common.error.forbidden");
    public static final String COMMON_ERROR_DATA_VALIDATE = I18n.getMessage("common.error.data.validate");
    public static final String COMMON_ERROR_SERVER_ERROR = I18n.getMessage("common.error.server.error");
    public static final String COMMON_ERROR_EXECUTE_THIRTY_SERVICE = I18n.getMessage("common.error.execute.thirty.service");
    public static final String COMMON_ERROR_IMPORT_DUPLICATE = I18n.getMessage("common.error.import.duplicate");
    public static final String FILE_IS_REQUIRED = I18n.getMessage("file.is.required");
    public static final String FILE_TYPE_NOT_SUPPORTED = I18n.getMessage("file.type.not.supported");
    public static final String FILE_SIZE_EXCEEDED = I18n.getMessage("file.size.exceeded");
    public static final String FILE_UPLOAD_FAILED = I18n.getMessage("file.upload.failed");
    public static final String FILE_DELETE_FAILED = I18n.getMessage("file.delete.failed");
    public static final String FILE_NOT_FOUND = I18n.getMessage("file.not.found");
    public static final String FILE_ACCESS_DENIED = I18n.getMessage("file.access.denied");
    public static final String TEMPLATE_GENERATION_ERROR = I18n.getMessage("template.generation.error");
    public static final String TEMPLATE_NOT_FOUND = I18n.getMessage("template.not.found");

    private static Locale getLocale() {
        return LocaleContextHolder.getLocale();
    }

    public static String getMessage(String msgCode) {
        return messageSource.getMessage(msgCode, null, getLocale());
    }

    public static String getMessage(String msgCode, Object... arg) {
        return String.format(messageSource.getMessage(msgCode, null, getLocale()), arg);
    }

}
