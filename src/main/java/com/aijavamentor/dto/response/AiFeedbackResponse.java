package com.aijavamentor.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AiFeedbackResponse(
        int score,
        String feedback,
        List<ExplanationBlock> explanation
) {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ExplanationBlock(
            String type,
            String content,
            String language
    ) {}
}