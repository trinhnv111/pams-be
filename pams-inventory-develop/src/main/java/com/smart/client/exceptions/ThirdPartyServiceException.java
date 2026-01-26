package com.smart.client.exceptions;


import com.smart.client.i18n.I18n;

public class ThirdPartyServiceException extends ApplicationException {
    public ThirdPartyServiceException() {
        super(I18n.COMMON_ERROR_EXECUTE_THIRTY_SERVICE);
    }

    public ThirdPartyServiceException(String mess) {
        super(mess);
    }
}
