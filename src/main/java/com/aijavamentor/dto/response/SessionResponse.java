package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.LearningMode;

public record SessionResponse(
        String sessionId,
        String topicName,
        LearningMode mode,
        int totalQuestions,
        String message
) {
}
