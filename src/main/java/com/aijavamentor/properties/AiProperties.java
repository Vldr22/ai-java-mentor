package com.aijavamentor.properties;

import com.aijavamentor.domain.enums.AiProvider;
import com.aijavamentor.domain.enums.AnthropicModel;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Настройки AI провайдера.
 * Поддерживает Anthropic Claude API.
 * TODO: добавить поддержку других провайдеров (OpenRouter, Groq и др.)
 */
@ConfigurationProperties(prefix = "app.ai")
public record AiProperties(
        AiProvider provider,
        AnthropicProperties anthropic
) {

    /**
     * Настройки Anthropic Claude API.
     */
    public record AnthropicProperties(
            String apiKey,
            AnthropicModel model,
            MaxTokensProperties maxTokens
    ) {}

    /**
     * Лимиты токенов по типу задачи.
     * generateQuestions — батч до 20 вопросов, нужен запас.
     * generateFeedback — структурированный JSON с фидбеком, достаточно меньше.
     */
    public record MaxTokensProperties(
            long generateQuestions,
            long generateFeedback
    ) {}
}