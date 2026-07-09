package com.aijavamentor.properties;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Суточный лимит расхода на AI.
 */
@Validated
@ConfigurationProperties(prefix = "app.budget")
public record BudgetProperties(
        @Positive int dailyLimitCents
) {
}