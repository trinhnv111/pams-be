package com.smart.client.exceptions;

import com.smart.client.i18n.I18n;

public class ClientIdNotFound extends ApplicationException {
    public ClientIdNotFound() {
        super(I18n.getMessage("app.not.exists"));
    }
}
