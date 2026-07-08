package com.aijavamentor.exception;

import com.aijavamentor.constants.ErrorMessages;
import com.aijavamentor.domain.enums.LearningMode;
import lombok.Getter;

@Getter
public class DemoLimitExceededException extends RuntimeException {

    private final LearningMode mode;

    private DemoLimitExceededException(String message, LearningMode mode) {
        super(message);
        this.mode = mode;
    }

    public static DemoLimitExceededException sessionLimit(LearningMode mode) {
        return new DemoLimitExceededException(
                String.format("%s%s", ErrorMessages.DEMO_SESSION_LIMIT_EXCEEDED, mode), mode);
    }

    public static DemoLimitExceededException questionLimit(LearningMode mode) {
        return new DemoLimitExceededException(
                String.format("%s%s", ErrorMessages.DEMO_QUESTION_LIMIT_EXCEEDED, mode), mode);
    }
}