package com.smart.client.exceptions;


import com.smart.client.i18n.I18n;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
public class ApplicationException extends RuntimeException {
  private byte[] errorFile; // Cho import
  private List<Map<String, Object>> errors; // Cho thủ công

  public ApplicationException(String message) {
    super(message);
  }

  public ApplicationException() {
    super(I18n.COMMON_ERROR_SERVER_ERROR);
  }

  public ApplicationException(String message, Object... objects) {
    super(I18n.getMessage(message, objects));
  }

  public ApplicationException(String message, byte[] errorFile) {
    super(message);
    this.errorFile = errorFile;
  }

  public ApplicationException(String message, List<Map<String, Object>> errors) {
    super(message);
    this.errors = errors;
  }

}