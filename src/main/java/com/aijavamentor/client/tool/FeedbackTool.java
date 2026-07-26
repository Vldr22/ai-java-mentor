package com.aijavamentor.client.tool;

import com.aijavamentor.client.anthropic.AnthropicMessageFactory;
import com.aijavamentor.client.anthropic.AnthropicQuestionsReader;
import lombok.experimental.UtilityClass;

/**
 * Контракт инструмента оценки ответа: имя инструмента, имена полей и допустимые
 * значения enum. Общая точка для сборки схемы ({@link AnthropicMessageFactory})
 * и чтения результата ({@link AnthropicQuestionsReader}).
 */
@UtilityClass
public class FeedbackTool {

    // ========== ИНСТРУМЕНТ ==========
    public final String NAME = "submit_feedback";
    public final String DESCRIPTION = "Вернуть структурную оценку ответа кандидата";

    // ========== ПОЛЯ ==========
    public final String FIELD_SCORE = "score";
    public final String FIELD_FEEDBACK = "feedback";
    public final String FIELD_EXPLANATION = "explanation";
    public final String FIELD_TYPE = "type";
    public final String FIELD_CONTENT = "content";
    public final String FIELD_LANGUAGE = "language";

    // ========== ОПИСАНИЯ ДЛЯ МОДЕЛИ ==========
    public final String SCORE_DESCRIPTION = "Балл от 0 до 10";
    public final String FEEDBACK_DESCRIPTION = "1-2 предложения - краткая оценка ответа, без кода";
    public final String EXPLANATION_DESCRIPTION = "Блоки разбора: чередование text и code, максимум 3-4";
}