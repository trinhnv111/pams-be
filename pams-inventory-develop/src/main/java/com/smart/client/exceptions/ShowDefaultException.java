package com.smart.client.exceptions;

import com.smart.client.i18n.I18n;

public class ShowDefaultException extends RuntimeException {
    public ShowDefaultException(String message) {
        super(I18n.getMessage(message));
    }
}
