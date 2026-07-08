package com.aijavamentor.properties;

import com.aijavamentor.domain.enums.LearningMode;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.Map;

/**
 * Лимиты сессии для роли DEMO.
 */
@Validated
@ConfigurationProperties(prefix = "app.demo")
public record DemoLimitProperties(
        @NotNull Map<LearningMode, @Positive Integer> maxQuestions,
        @Positive int maxSessionsPerMode
) {
}