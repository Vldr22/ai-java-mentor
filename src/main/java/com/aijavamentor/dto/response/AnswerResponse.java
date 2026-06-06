package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.SelfEvaluation;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AnswerResponse(
        String answerId,
        Integer score,
        AiFeedbackResponse aiFeedback,
        SelfEvaluation selfEvaluation,
        boolean sessionCompleted,
        String message
) {
}
