package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;

import java.util.List;

public record SessionResultResponse(
        String sessionId,
        String topicName,
        LearningMode mode,
        SessionLength sessionLength,
        int totalQuestions,
        Double averageScore,
        List<AnsweredQuestionSummary> answers
) {
}
