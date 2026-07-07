package com.aijavamentor.exception;

import com.aijavamentor.constants.ErrorMessages;
import lombok.Getter;

@Getter
public class InvalidSessionStateException extends RuntimeException {

    private final String sessionId;

    private InvalidSessionStateException(String message, String sessionId) {
        super(message);
        this.sessionId = sessionId;
    }

    public static InvalidSessionStateException notPrepared(String sessionId) {
        return new InvalidSessionStateException(
                String.format("%s%s", ErrorMessages.SESSION_NOT_PREPARED, sessionId), sessionId);
    }

    public static InvalidSessionStateException questionsExhausted(String sessionId) {
        return new InvalidSessionStateException(
                String.format("%s%s", ErrorMessages.SESSION_QUESTIONS_EXHAUSTED, sessionId), sessionId);
    }
}
