package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;

public record SessionResponse(
        String sessionId,
        String topicName,
        LearningMode mode,
        SessionLength sessionLength,
        int totalQuestions,
        Double averageScore
) {
}
