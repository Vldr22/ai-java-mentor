package com.aijavamentor.properties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Настройки пула вопросов: генерация (раздельно по типу контента), кэш и порог эталонного ответа.
 * Параметры генерации (batchSize, refillThreshold, maxBatchSize) разделены по типу контента —
 * у теории и код-ревью разные оптимальные размеры батча. Общие параметры (cacheTtlDays,
 * exemplaryMinScore) от типа контента не зависят.
 */
@Validated
@ConfigurationProperties(prefix = "app.questions")
public record QuestionProperties(
        @Positive int cacheTtlDays,
        int exemplaryMinScore,
        @NotNull @Valid GenerationConfig theory,
        @NotNull @Valid GenerationConfig codeReview
) {

    public record GenerationConfig(
            @Positive int batchSize,
            int refillThreshold,
            @Positive int maxBatchSize
    ) {
    }
}
