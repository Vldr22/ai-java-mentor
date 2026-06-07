package com.aijavamentor.exception;

import com.aijavamentor.constants.ErrorMessages;
import lombok.Getter;

@Getter
public class AiParseException extends RuntimeException {

    private final String parseType;

    public static final String TYPE_FEEDBACK = "feedback";
    public static final String TYPE_QUESTIONS = "questions";

    private AiParseException(String message, String parseType) {
        super(message);
        this.parseType = parseType;
    }

    public static AiParseException feedbackParseFailed() {
        return new AiParseException(ErrorMessages.AI_PARSE_FEEDBACK_FAILED, TYPE_FEEDBACK);
    }

    public static AiParseException questionsParseFailed() {
        return new AiParseException(ErrorMessages.AI_PARSE_QUESTIONS_FAILED, TYPE_QUESTIONS);
    }
}
