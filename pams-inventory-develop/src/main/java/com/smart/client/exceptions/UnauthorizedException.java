package com.smart.client.exceptions;

public class UnauthorizedException extends ApplicationException {
    public UnauthorizedException() {
        super(Errors.UNAUTHORIZED.getMessage());
    }
}