package com.aijavamentor.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Модели Anthropic с их API-идентификаторами. Активная выбирается в {@code app.ai.anthropic.model}.
 */
@Getter
@RequiredArgsConstructor
public enum AnthropicModel {
    HAIKU("claude-haiku-4-5-20251001"),
    SONNET("claude-sonnet-5"),
    OPUS("claude-opus-4-8");

    private final String modelId;
}
