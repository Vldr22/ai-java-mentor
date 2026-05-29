package com.aijavamentor.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AnthropicModel {
    HAIKU("claude-haiku-4-5"),
    SONNET("claude-sonnet-4-6"),
    OPUS("claude-opus-4-5");

    private final String modelId;
}
