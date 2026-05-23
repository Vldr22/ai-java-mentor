package com.aijavamentor.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.quiz")
public record QuizProperties(
        boolean aiEvaluationEnabled,
        int batchSize,
        int refillThreshold,
        int maxBatchSize
) {
}
