package com.revplay.user.exception;

public class AuthConflictException extends AuthException {

    public AuthConflictException(String message) {
        super(message);
    }
}
