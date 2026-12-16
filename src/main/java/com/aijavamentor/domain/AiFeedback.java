package com.aijavamentor.domain;

import com.aijavamentor.domain.enums.CodeLanguage;
import com.aijavamentor.domain.enums.ExplanationType;

import java.util.List;

/**
 * Оценка ответа пользователя от AI. Value object, встраивается в {@link Answer}.
 */
public record AiFeedback(
        int score,
        String feedback,
        List<ExplanationBlock> explanation
) {
    public record ExplanationBlock(
            ExplanationType type,
            String content,
            CodeLanguage language
    ) {
    }
}