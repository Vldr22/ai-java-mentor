package com.aijavamentor.dto.request;

import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SelfEvaluation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Ответ пользователя в режиме FLASHCARD — самооценка KNOWN/UNKNOWN.
 */
public record FlashcardAnswerRequest(
        @NotBlank(message = "ID вопроса не может быть пустым")
        String questionId,

        @NotNull(message = "Самооценка обязательна")
        SelfEvaluation selfEvaluation
) implements SubmitAnswerRequest {

    @Override
    public LearningMode mode() {
        return LearningMode.FLASHCARD;
    }
}
