package com.aijavamentor.dto.response;

/**
 * Завершение потока оценки с признаком того, пройдена ли сессия целиком.
 */
public record FeedbackCompleteResponse(
        boolean sessionCompleted
) {
}
