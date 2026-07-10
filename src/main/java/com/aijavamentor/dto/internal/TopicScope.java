package com.aijavamentor.dto.internal;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;

/**
 * Пара (тема, тип контента) - единая координата темы для группировки, ключей и агрегатов.
 */
public record TopicScope(
        TopicName topicName,
        ContentType contentType
) {
}