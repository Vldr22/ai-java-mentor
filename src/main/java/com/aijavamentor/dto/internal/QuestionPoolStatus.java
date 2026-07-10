package com.aijavamentor.dto.internal;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;

/**
 * Состояние пула вопросов темы по типу контента: сколько накоплено против лимита.
 */
public record QuestionPoolStatus(
        TopicName topicName,
        ContentType contentType,
        int count,
        int limit
) {
}
