package com.aijavamentor.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Настройки пула вопросов: генерация (раздельно по типу контента), кэш и порог эталонного ответа.
 * Параметры генерации (batchSize, refillThreshold, maxBatchSize) разделены по типу контента —
 * у теории и код-ревью разные оптимальные размеры батча. Общие параметры (cacheTtlDays,
 * exemplaryMinScore) от типа контента не зависят.
 */
@ConfigurationProperties(prefix = "app.questions")
public record QuestionProperties(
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
