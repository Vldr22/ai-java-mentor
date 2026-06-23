package com.aijavamentor.exception;

import com.aijavamentor.constants.ErrorMessages;
import com.aijavamentor.domain.enums.LearningMode;
import lombok.Getter;

/**
 * Режим обучения не поддерживает запрошенный способ обработки ответа.
 */
@Getter
public class UnsupportedLearningModeException extends RuntimeException {

    private final LearningMode mode;

    private UnsupportedLearningModeException(String message, LearningMode mode) {
        super(message);
        this.mode = mode;
    }

    public static UnsupportedLearningModeException streamingNotSupported(LearningMode mode) {
        return new UnsupportedLearningModeException(
                String.format("%s%s", ErrorMessages.STREAMING_NOT_SUPPORTED, mode),
                mode
        );
    }

    public static UnsupportedLearningModeException syncNotSupported(LearningMode mode) {
        return new UnsupportedLearningModeException(
                String.format("%s%s", ErrorMessages.SYNC_NOT_SUPPORTED, mode),
                mode
        );
    }
}
