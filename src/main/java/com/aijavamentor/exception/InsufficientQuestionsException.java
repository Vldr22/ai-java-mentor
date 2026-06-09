package com.aijavamentor.exception;

import com.aijavamentor.constants.ErrorMessages;
import lombok.Getter;

@Getter
public class InsufficientQuestionsException extends RuntimeException {
    private final String topicName;
    private final int required;
    private final int available;

    private InsufficientQuestionsException(String message, String topicName, int required, int available) {
        super(message);
        this.topicName = topicName;
        this.required = required;
        this.available = available;
    }

    public static InsufficientQuestionsException forTopic(String topicName, int required, int available) {
        return new InsufficientQuestionsException(
                String.format("%s%s, required: %d, available: %d",
                        ErrorMessages.INSUFFICIENT_QUESTIONS, topicName, required, available),
                topicName, required, available
        );
    }
}
