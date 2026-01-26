package com.smart.client.exceptions;

import com.smart.client.i18n.I18n;

public class ValidateException extends RuntimeException {

  public ValidateException(String message, Object... objects) {
    super(I18n.getMessage(message, objects));
  }
}
