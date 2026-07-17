package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.SelfEvaluation;

public record AnswerResponse(
        String answerId,
        Integer score,
        AiFeedbackResponse aiFeedback,
        SelfEvaluation selfEvaluation,
        boolean sessionCompleted
) {
}
