package com.aijavamentor.exception;

import com.aijavamentor.constants.ErrorMessages;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.TopicName;
import lombok.Getter;

/**
 * Запрос нарушает правило учебного сценария (длина сессии для DEMO, режим ответа) - клиентская ошибка 400.
 */
@Getter
public class InvalidLearningRequestException extends RuntimeException {

    private final String identifier;

    private InvalidLearningRequestException(String message, String identifier) {
        super(message);
        this.identifier = identifier;
    }

    public static InvalidLearningRequestException demoSessionLengthNotAllowed(SessionLength requested) {
        return new InvalidLearningRequestException(
                String.format("%s%s", ErrorMessages.DEMO_SESSION_LENGTH_NOT_ALLOWED, requested),
                requested.name()
        );
    }

    public static InvalidLearningRequestException topicNotSupported(TopicName topicName, ContentType contentType) {
        return new InvalidLearningRequestException(
                String.format("%s%s / %s", ErrorMessages.TOPIC_NOT_SUPPORTED, topicName, contentType),
                topicName.name()
        );
    }

    public static InvalidLearningRequestException modeMismatch(LearningMode expected, LearningMode actual) {
        return new InvalidLearningRequestException(
                String.format("%sожидался %s, получен %s", ErrorMessages.LEARNING_MODE_MISMATCH, expected, actual),
                actual.name()
        );
    }

    public static InvalidLearningRequestException streamingNotSupported(LearningMode mode) {
        return new InvalidLearningRequestException(
                String.format("%s%s", ErrorMessages.STREAMING_NOT_SUPPORTED, mode),
                mode.name()
        );
    }

    public static InvalidLearningRequestException syncNotSupported(LearningMode mode) {
        return new InvalidLearningRequestException(
                String.format("%s%s", ErrorMessages.SYNC_NOT_SUPPORTED, mode),
                mode.name()
        );
    }
}
