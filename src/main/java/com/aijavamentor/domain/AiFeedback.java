package com.aijavamentor.domain;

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
            String type,
            String content,
            String language
    ) {}
}
