package com.revplay.user.exception;

public class AuthForbiddenException extends AuthException {

    public AuthForbiddenException(String message) {
        super(message);
    }
}
