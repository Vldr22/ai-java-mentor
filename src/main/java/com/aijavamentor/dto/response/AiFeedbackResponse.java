package com.aijavamentor.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AiFeedbackResponse(
        int score,
        String feedback,
        String explanation,
        List<String> tips
) {
}
