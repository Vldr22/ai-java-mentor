package com.aijavamentor.ai_client;

/**
 * Внутренний запрос к Anthropic API.
 * Инкапсулирует параметры сборки запроса: промпт, имя системного промпта и лимит токенов.
 */
record AnthropicApiCall(
        String userPrompt,
        String systemPromptName,
        long maxTokens
) {
}
