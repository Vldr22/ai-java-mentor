package com.aijavamentor.dto.request;

import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.validation.AnswerLength;
import jakarta.validation.constraints.NotBlank;

/**
 * Ответ пользователя в режиме CODE_REVIEW —  текстовый ответ для оценки AI.
 */
public record CodeReviewAnswerRequest(
        @NotBlank(message = "ID вопроса не может быть пустым")
        String questionId,

        @NotBlank(message = "Ответ не может быть пустым")
        @AnswerLength
        String userAnswer
) implements SubmitAnswerRequest {

    @Override
    public LearningMode mode() {
        return LearningMode.CODE_REVIEW;
    }

}

