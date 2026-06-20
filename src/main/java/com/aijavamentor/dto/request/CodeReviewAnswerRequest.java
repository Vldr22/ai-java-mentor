package com.aijavamentor.dto.request;

import com.aijavamentor.constants.ValidationMessages;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.validation.AnswerLength;
import jakarta.validation.constraints.NotBlank;

public record CodeReviewAnswerRequest(
        @NotBlank(message = ValidationMessages.QUESTION_ID_REQUIRED)
        String questionId,

        @NotBlank(message = ValidationMessages.ANSWER_REQUIRED)
        @AnswerLength
        String userAnswer
) implements SubmitAnswerRequest {

    @Override
    public LearningMode mode() {
        return LearningMode.CODE_REVIEW;
    }

}

