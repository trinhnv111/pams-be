package com.smart.client.exceptions;

public class NotFoundException extends ApplicationException {
    public NotFoundException() {
        super(Errors.NOT_FOUND.getMessage());
    }
}