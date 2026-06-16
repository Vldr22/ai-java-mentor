package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SessionResultResponse(
        String sessionId,
        String topicName,
        LearningMode mode,
        SessionLength sessionLength,
        int totalQuestions,
        Double averageScore,
        String message,
        List<AnsweredQuestionSummary> answers
) {
}
