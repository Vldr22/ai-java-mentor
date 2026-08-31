package com.aijavamentor.constants;

import lombok.experimental.UtilityClass;

/**
 * Сообщения валидации пользовательского ввода.
 */
@UtilityClass
public class ValidationMessages {

    public final String TOPIC_REQUIRED = "Тема не может быть пустой";
    public final String MODE_REQUIRED = "Режим не может быть пустым";
    public final String SESSION_LENGTH_REQUIRED = "Длина сессии не может быть пустой";
    public final String QUESTION_ID_REQUIRED = "ID вопроса не может быть пустым";
    public final String ANSWER_REQUIRED = "Ответ не может быть пустым";
    public final String SELF_EVALUATION_REQUIRED = "Самооценка обязательна";
    public final String ANSWER_TOO_LONG = "Ответ превышает допустимую длину";
    public final String KEY_REQUIRED = "Ключ доступа не может быть пустым";
    public final String DESCRIPTION_REQUIRED = "Описание не может быть пустым";
    public final String DESCRIPTION_TOO_LONG = "Описание превышает допустимую длину";
    public final String STATUS_REQUIRED = "Статус не может быть пустым";

}
