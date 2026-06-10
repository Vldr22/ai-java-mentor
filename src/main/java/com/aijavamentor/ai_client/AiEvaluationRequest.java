package com.aijavamentor.ai_client;

import com.aijavamentor.domain.enums.LearningMode;

/**
 * Запрос на оценку ответа пользователя через AI.
 * Инкапсулирует все параметры необходимые AI клиенту.
 */
public record AiEvaluationRequest(
        String question,
        String userAnswer,
        LearningMode mode
) {}
