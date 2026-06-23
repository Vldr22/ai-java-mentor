package com.aijavamentor.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Провайдеры AI сервисов.
 */
@Getter
@RequiredArgsConstructor
public enum AiProvider {

    ANTHROPIC("Anthropic");

    private final String displayName;
}