package com.aijavamentor.dto.internal;

import com.aijavamentor.domain.enums.ContentType;

/**
 * Данные для обновления статистики вопроса после ответа пользователя.
 */
public record QuestionStatsUpdate(
        String questionId,
        String topicName,
        ContentType contentType,
        int score,
        String userAnswer
) {
}
