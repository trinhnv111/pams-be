package com.smart.client.exceptions;

import com.smart.client.i18n.I18n;

public class RecordDoesNotExistException extends ApplicationException {

    public RecordDoesNotExistException(String message) {
        super(I18n.getMessage(message));
    }

    public RecordDoesNotExistException() {
        this("record.not.exists");
    }
}
