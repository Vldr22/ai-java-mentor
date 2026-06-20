package com.aijavamentor.dto.request;

import com.aijavamentor.constants.ValidationMessages;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SelfEvaluation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record FlashcardAnswerRequest(
        @NotBlank(message = ValidationMessages.QUESTION_ID_REQUIRED)
        String questionId,

        @NotNull(message = ValidationMessages.SELF_EVALUATION_REQUIRED)
        SelfEvaluation selfEvaluation
) implements SubmitAnswerRequest {

    @Override
    public LearningMode mode() {
        return LearningMode.FLASHCARD;
    }
}
