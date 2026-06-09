package com.aijavamentor.dto.internal;

import com.aijavamentor.domain.enums.SelfEvaluation;

/**
 * Контекст обработки ответа пользователя.
 * Передаётся в стратегии AnswerProcessor со всеми необходимыми данными.
 */
public record AnswerContext(
        String sessionId,
        String topicName,
        String questionId,
        String questionContent,
        String userAnswer,
        SelfEvaluation selfEvaluation
) {
}
