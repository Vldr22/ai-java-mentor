package com.aijavamentor.exception;

import com.aijavamentor.constants.ErrorMessages;
import com.aijavamentor.domain.enums.LearningMode;
import lombok.Getter;

@Getter
public class LearningModeMismatchException extends RuntimeException {

    private final LearningMode expected;
    private final LearningMode actual;

    private LearningModeMismatchException(String message, LearningMode expected, LearningMode actual) {
        super(message);
        this.expected = expected;
        this.actual = actual;
    }

    public static LearningModeMismatchException forModes(LearningMode expected, LearningMode actual) {
        return new LearningModeMismatchException(
                String.format("%sожидался %s, получен %s",
                        ErrorMessages.LEARNING_MODE_MISMATCH, expected, actual),
                expected, actual
        );
    }
}
