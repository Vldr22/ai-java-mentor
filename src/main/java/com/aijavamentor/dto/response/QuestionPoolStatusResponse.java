package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;

public record QuestionPoolStatusResponse(
        TopicName topicName,
        ContentType contentType,
        int count,
        int limit
) {
}