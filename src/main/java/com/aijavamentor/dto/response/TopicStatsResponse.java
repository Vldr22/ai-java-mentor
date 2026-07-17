package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.ContentType;

import java.time.LocalDateTime;

public record TopicStatsResponse(
        String topicName,
        ContentType contentType,
        int totalSessions,
        int totalQuestions,
        Double averageScore,
        LocalDateTime lastPracticedAt
) {
}
