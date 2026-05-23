package com.aijavamentor.dto.request;

import com.aijavamentor.domain.enums.SelfEvaluation;
import jakarta.validation.constraints.NotBlank;

public record SubmitAnswerRequest(
        @NotBlank(message = "ID вопроса не может быть пустым")
        String questionId,

        String userAnswer,

        SelfEvaluation selfEvaluation
) {
}
