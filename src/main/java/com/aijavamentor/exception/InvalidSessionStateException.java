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

    /**
     * Сессия изменилась или ответ относится к другому вопросу.
     */
    public static InvalidSessionStateException answerConflict(String sessionId) {
        return new InvalidSessionStateException(ErrorMessages.SESSION_ANSWER_CONFLICT + sessionId, sessionId);
    }

    /**
     * Сессия не готова к завершению или её прогресс изменился.
     */
    public static InvalidSessionStateException finishConflict(String sessionId) {
        return new InvalidSessionStateException(ErrorMessages.SESSION_FINISH_CONFLICT + sessionId, sessionId);
    }

    /**
     * Запрос следующего вопроса после завершения сессии.
     */
    public static InvalidSessionStateException alreadyFinished(String sessionId) {
        return new InvalidSessionStateException(ErrorMessages.SESSION_ALREADY_FINISHED + sessionId, sessionId);
    }

    public static InvalidSessionStateException questionsExhausted(String sessionId) {
        return new InvalidSessionStateException(
                String.format("%s%s", ErrorMessages.SESSION_QUESTIONS_EXHAUSTED, sessionId), sessionId);
    }
}
