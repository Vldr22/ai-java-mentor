package com.aijavamentor.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Настройки Quiz и кэширования вопросов.
 */
@ConfigurationProperties(prefix = "app.quiz")
public record QuizProperties(
        boolean aiEvaluationEnabled,
        int batchSize,
        int refillThreshold,
        int maxBatchSize,
        int cacheTtlDays
) {
}
