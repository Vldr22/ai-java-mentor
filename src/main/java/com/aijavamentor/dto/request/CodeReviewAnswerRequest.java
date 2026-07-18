package com.aijavamentor.dto.request;

import com.aijavamentor.constants.ValidationMessages;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.validation.AnswerLength;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Ответ в режиме CODE_REVIEW - ревью кода, оценивается AI")
public record CodeReviewAnswerRequest(
        @Schema(description = "Id вопроса, на который отвечает пользователь", example = "6a52098a1874ec55b9a8f20b")
        @NotBlank(message = ValidationMessages.QUESTION_ID_REQUIRED)
        String questionId,

        @Schema(description = "Ревью кода из вопроса")
        @NotBlank(message = ValidationMessages.ANSWER_REQUIRED)
        @AnswerLength
        String userAnswer
) implements SubmitAnswerRequest {

    @Override
    public LearningMode mode() {
        return LearningMode.CODE_REVIEW;
    }

}

