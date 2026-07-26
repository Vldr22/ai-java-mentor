package com.aijavamentor.client.tool;

import com.aijavamentor.client.anthropic.AnthropicMessageFactory;
import com.aijavamentor.client.anthropic.AnthropicQuestionsReader;
import lombok.experimental.UtilityClass;

/**
 * Контракт инструмента генерации вопросов: имя инструмента и поле результата.
 * Общая точка для сборки схемы ({@link AnthropicMessageFactory}) и чтения
 * результата ({@link AnthropicQuestionsReader}).
 */
@UtilityClass
public class QuestionsTool {

    public final String NAME = "submit_questions";
    public final String DESCRIPTION = "Вернуть сгенерированные вопросы для собеседования";

    public final String FIELD_QUESTIONS = "questions";
    public final String QUESTIONS_DESCRIPTION = "Список сформулированных вопросов";
}
