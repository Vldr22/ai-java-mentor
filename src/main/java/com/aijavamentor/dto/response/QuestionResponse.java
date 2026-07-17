package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.ContentType;

public record QuestionResponse(
        String questionId,
        String content,
        ContentType contentType,
        String referenceAnswer
) {
}
