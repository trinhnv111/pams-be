package com.smart.client.exceptions;

import com.smart.client.utils.JsonUtil;

public class ValidateDuplicateException extends RuntimeException {

  public ValidateDuplicateException(Object o) {
    super(JsonUtil.toJson(o));
  }
}
