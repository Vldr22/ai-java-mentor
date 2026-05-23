package com.aijavamentor.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record QuestionResponse(
        String questionId,
        String content,
        String referenceAnswer
) {
}
