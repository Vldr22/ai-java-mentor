package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.ContentType;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TopicStatsResponse(
        String topicName,
        ContentType contentType,
        int totalSessions,
        int totalQuestions,
        Double averageScore,
        LocalDateTime lastPracticedAt
) {
}
