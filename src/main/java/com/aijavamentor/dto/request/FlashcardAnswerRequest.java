package com.aijavamentor.dto.request;

import com.aijavamentor.constants.ValidationMessages;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SelfEvaluation;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Ответ в режиме FLASHCARD - самооценка, AI не вызывается")
public record FlashcardAnswerRequest(
        @Schema(description = "Id вопроса, на который отвечает пользователь", example = "6a52098a1874ec55b9a8f20b")
        @NotBlank(message = ValidationMessages.QUESTION_ID_REQUIRED)
        String questionId,

        @Schema(description = "Самооценка пользователя", example = "KNOWN")
        @NotNull(message = ValidationMessages.SELF_EVALUATION_REQUIRED)
        SelfEvaluation selfEvaluation
) implements SubmitAnswerRequest {

    @Override
    public LearningMode mode() {
        return LearningMode.FLASHCARD;
    }
}
