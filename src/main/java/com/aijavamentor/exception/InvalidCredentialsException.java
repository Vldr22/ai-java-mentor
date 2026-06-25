package com.aijavamentor.exception;

import com.aijavamentor.constants.ErrorMessages;

public class InvalidCredentialsException extends RuntimeException {

    private InvalidCredentialsException(String message) {
        super(message);
    }

    public static InvalidCredentialsException invalidKey() {
        return new InvalidCredentialsException(ErrorMessages.INVALID_ACCESS_KEY);
    }
}