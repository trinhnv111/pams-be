package com.smart.client.exceptions;

import org.springframework.http.HttpStatus;

public interface AbstractError {

    String getMessage();

    int getCode();

    HttpStatus getHttpStatus();

}
