package com.aijavamentor.ai_client;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.LearningMode;

/**
 * Резолвер имён промптов по режиму обучения и типу контента.
 * Инкапсулирует маппинг mode/contentType -> имя промпта,
 * изолируя эту логику от AI клиента и доменного слоя.
 */
public interface PromptResolver {

    String resolveSystemPrompt(LearningMode mode);

    String resolveFeedbackPrompt(LearningMode mode);

    String resolveGenerationPrompt(ContentType contentType);

}
