package com.aijavamentor.properties;

import com.aijavamentor.domain.enums.AiProvider;
import com.aijavamentor.domain.enums.AnthropicModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Настройки AI провайдера.
 */
@Validated
@ConfigurationProperties(prefix = "app.ai")
public record AiProperties(
        @NotNull AiProvider provider,
        @Valid @NotNull AnthropicProperties anthropic
) {

    /**
     * Настройки Anthropic Claude API.
     */
    public record AnthropicProperties(
            @NotBlank String apiKey,
            @NotNull AnthropicModel model,
            @Valid @NotNull MaxTokensProperties maxTokens
    ) {}

    /**
     * Лимиты токенов по типу задачи.
     * generateQuestions — батч до 20 вопросов, нужен запас.
     * generateFeedback — структурированный JSON с фидбеком, достаточно меньше.
     */
    public record MaxTokensProperties(
            @Positive long generateQuestions,
            @Positive long generateFeedback
    ) {}
}