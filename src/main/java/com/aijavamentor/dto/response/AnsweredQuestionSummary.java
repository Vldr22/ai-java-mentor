package com.aijavamentor.dto.response;

public record AnsweredQuestionSummary(
        String questionId,
        String questionContent,
        int score
) {
}
