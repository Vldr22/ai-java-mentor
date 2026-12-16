package com.aijavamentor.dto.internal;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;

/**
 * Начисление статистики темы после завершённой сессии.
 */
public record TopicStatsUpdate(
        String ownerId,
        TopicName topicName,
        ContentType contentType,
        int totalQuestions,
        double averageScore
) {
}