package com.aijavamentor.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Настройки генерации вопросов и кэширования.
 * Параметры генерации (batchSize, refillThreshold, maxBatchSize) разделены
 * по типу контента — у теории и код-ревью разные оптимальные размеры батча.
 * Общие параметры (cacheTtlDays, exemplaryMinScore) не зависят от типа контента.
 */
@ConfigurationProperties(prefix = "app.quiz")
public record QuizProperties(
        boolean aiFeedbackEnabled,
        int cacheTtlDays,
        int exemplaryMinScore,
        GenerationConfig theory,
        GenerationConfig codeReview
) {

    public record GenerationConfig(
            int batchSize,
            int refillThreshold,
            int maxBatchSize
    ) {}
}
