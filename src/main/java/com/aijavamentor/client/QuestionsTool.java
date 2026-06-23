package com.aijavamentor.client;

import lombok.experimental.UtilityClass;

/**
 * Контракт инструмента генерации вопросов: имя инструмента и поле результата.
 * Общая точка для сборки схемы ({@link AnthropicMessageFactory}) и чтения
 * результата ({@link AnthropicResponseReader}).
 */
@UtilityClass
public class QuestionsTool {

    public final String NAME = "submit_questions";
    public final String FIELD = "questions";
    public final String DESCRIPTION = "Вернуть сгенерированные вопросы для собеседования";
    public final String FIELD_DESCRIPTION = "Список сформулированных вопросов";
}
