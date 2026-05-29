package com.aijavamentor.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ErrorMessages {

    // ========== BUSINESS ==========
    public static final String QUESTION_NOT_FOUND = "Вопрос не найден: ";
    public static final String SESSION_NOT_FOUND = "Сессия не найдена: ";
    public static final String TOPIC_STATS_NOT_FOUND = "Статистика не найдена для темы: ";

    // ========== REQUEST ==========
    public static final String INVALID_REQUEST_BODY = "Некорректное тело запроса";
    public static final String INVALID_ARGUMENT = "Некорректный аргумент";
    public static final String MISSING_PARAMETER = "Отсутствует обязательный параметр";
    public static final String INVALID_PARAMETER_TYPE = "Некорректный тип параметра";
    public static final String METHOD_NOT_ALLOWED = "Метод не поддерживается";

    // ========== VALIDATION ==========
    public static final String VALIDATION_FAILED = "Ошибка валидации";

    // ========== GENERAL ==========
    public static final String INTERNAL_SERVER_ERROR = "Внутренняя ошибка сервера";

    // ========== RESOURCES ==========
    public static final String PROMPT_NOT_FOUND = "Промпт не найден: ";
    public static final String PROMPT_LOAD_FAILED = "Не удалось загрузить промпт: ";

    // ========== AI ==========
    public static final String AI_SERVICE_CALL_FAILED = "AI сервис недоступен: ";
    public static final String AI_UNKNOWN_PROVIDER = "Неизвестный AI провайдер: ";
}
