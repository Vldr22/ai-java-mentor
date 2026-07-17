package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.CodeLanguage;
import com.aijavamentor.domain.enums.ExplanationType;

import java.util.List;

public record AiFeedbackResponse(
        int score,
        String feedback,
        List<ExplanationBlock> explanation
) {
    public record ExplanationBlock(
            ExplanationType type,
            String content,
            CodeLanguage language
    ) {}
}