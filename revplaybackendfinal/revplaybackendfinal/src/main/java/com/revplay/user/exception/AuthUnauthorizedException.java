package com.revplay.user.exception;

public class AuthUnauthorizedException extends AuthException {

    public AuthUnauthorizedException(String message) {
        super(message);
    }
}
