package com.aijavamentor.client;

/**
 * Расход токенов одного AI-вызова: обычный input/output + кэш (запись/чтение).
 */
public record AiTokenUsage(
        long inputTokens,
        long outputTokens,
        long cacheCreationTokens,
        long cacheReadTokens
) {
}
