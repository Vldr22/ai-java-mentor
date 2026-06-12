package com.aijavamentor.exception;

import com.aijavamentor.constants.ErrorMessages;
import com.aijavamentor.domain.enums.LearningMode;
import lombok.Getter;

@Getter
public class StreamingNotSupportedException extends RuntimeException {

    private final LearningMode mode;

    private StreamingNotSupportedException(String message, LearningMode mode) {
        super(message);
        this.mode = mode;
    }

    public static StreamingNotSupportedException forMode(LearningMode mode) {
        return new StreamingNotSupportedException(
                String.format("%s%s", ErrorMessages.STREAMING_NOT_SUPPORTED, mode),
                mode
        );
    }
}
