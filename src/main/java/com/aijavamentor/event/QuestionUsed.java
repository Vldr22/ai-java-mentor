package com.aijavamentor.event;

import com.aijavamentor.domain.enums.ContentType;

/**
 * Использование вопроса, учтённое в статистике MongoDB.
 */
public record QuestionUsed(
        String topicName,
        ContentType contentType,
        String questionId
) {
}
