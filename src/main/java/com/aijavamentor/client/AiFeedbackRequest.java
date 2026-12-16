package com.aijavamentor.client;

import com.aijavamentor.domain.enums.ContentType;

public record AiFeedbackRequest(
        String question,
        String userAnswer,
        ContentType contentType
) {
}