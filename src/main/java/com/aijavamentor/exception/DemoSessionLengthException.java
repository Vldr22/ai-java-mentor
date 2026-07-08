package com.aijavamentor.exception;

import com.aijavamentor.constants.ErrorMessages;
import com.aijavamentor.domain.enums.SessionLength;
import lombok.Getter;

@Getter
public class DemoSessionLengthException extends RuntimeException {

    private final SessionLength requested;

    private DemoSessionLengthException(String message, SessionLength requested) {
        super(message);
        this.requested = requested;
    }

    public static DemoSessionLengthException notAllowed(SessionLength requested) {
        return new DemoSessionLengthException(
                String.format("%s%s", ErrorMessages.DEMO_SESSION_LENGTH_NOT_ALLOWED, requested),
                requested
        );
    }
}