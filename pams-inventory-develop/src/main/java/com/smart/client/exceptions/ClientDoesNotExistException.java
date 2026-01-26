package com.smart.client.exceptions;

import com.smart.client.i18n.I18n;

public class ClientDoesNotExistException extends ApplicationException {
    public ClientDoesNotExistException(String name) {
        super(I18n.getMessage("client.not.exist", name));
    }
}
