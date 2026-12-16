package com.aijavamentor.constants;

import lombok.experimental.UtilityClass;

/**
 * Тексты ошибок API.
 */
@UtilityClass
public class ErrorMessages {

    // ========== BUSINESS ==========
    public final String QUESTION_NOT_FOUND = "Вопрос не найден: ";
    public final String SESSION_NOT_FOUND = "Сессия не найдена: ";
    public final String SESSION_NOT_PREPARED = "Сессия не подготовлена: ";
    public final String SESSION_ALREADY_FINISHED = "Сессия уже завершена: ";
    public final String SESSION_FINISH_CONFLICT = "Текущее состояние сессии не допускает завершение: ";
    public final String SESSION_ANSWER_CONFLICT = "Сессия не принимает ответ на этот вопрос: ";
    public final String SESSION_QUESTIONS_EXHAUSTED = "Вопросы сессии исчерпаны: ";
    public final String TOPIC_STATS_NOT_FOUND = "Статистика не найдена для темы: ";
    public final String ACCESS_KEY_NOT_FOUND = "Ключ доступа не найден: ";

    // ========== REQUEST ==========
    public final String INVALID_REQUEST_BODY = "Некорректное тело запроса";
    public final String INVALID_ARGUMENT = "Некорректный аргумент";
    public final String MISSING_PARAMETER = "Отсутствует обязательный параметр";
    public final String INVALID_PARAMETER_TYPE = "Некорректный тип параметра";
    public final String METHOD_NOT_ALLOWED = "Метод не поддерживается";
    public final String RESOURCE_NOT_FOUND = "Ресурс не найден";
    public final String INVALID_DATE_RANGE = "Начальная дата диапазона позже конечной: ";

    // ========== VALIDATION ==========
    public final String VALIDATION_FAILED = "Ошибка валидации";
    public final String LEARNING_MODE_MISMATCH = "Режим запроса не совпадает с режимом сессии: ";
    public final String TOPIC_NOT_SUPPORTED = "Тема не поддерживает этот тип содержимого: ";
    public final String STREAMING_NOT_SUPPORTED = "Стриминг не поддерживается для режима: ";
    public final String SYNC_NOT_SUPPORTED = "Режим требует потоковой обработки ответа: ";

    // ========== GENERAL ==========
    public final String INTERNAL_SERVER_ERROR = "Внутренняя ошибка сервера";

    // ========== RESOURCES ==========
    public final String PROMPT_LOAD_FAILED = "Не удалось загрузить промпт: ";
    public final String THEORY_LIMITS_INCOMPLETE = "В topics.yml описаны не все темы для теории";
    public final String INSUFFICIENT_QUESTIONS = "Недостаточно вопросов по теме!: ";

    // ========== AI ==========
    public final String AI_SERVICE_CALL_FAILED = "AI сервис недоступен: ";
    public final String AI_STREAM_FAILED = "Ошибка стриминга AI провайдера: ";
    public final String AI_PARSE_FEEDBACK_FAILED = "Не удалось распарсить AI фидбек";
    public final String AI_PARSE_QUESTIONS_FAILED = "Не удалось распарсить батч вопросов";
    public final String UNKNOWN_EXPLANATION_TYPE = "Неизвестный тип блока объяснения: ";
    public final String UNKNOWN_CODE_LANGUAGE = "Неизвестный язык code-блока: ";
    public final String AI_RATE_LIMIT = "Превышен лимит запросов к AI сервису";
    public final String AI_NETWORK_ERROR = "Ошибка сети при обращении к AI сервису";
    public final String AI_BUDGET_EXCEEDED = "Суточный бюджет на AI исчерпан, попробуйте позже";
    public final String AI_TEMPORARILY_UNAVAILABLE = "AI сервис временно недоступен, попробуйте позже";
    public final String AI_PRICING_MISSING_FOR_MODEL = "Не задана цена для активной модели %s в app.ai.anthropic.pricing.rates";

    // ========== SECURITY ==========
    public final String WEAK_KEY_MESSAGE = "Секретный ключ слишком короткий для HS256 (нужно минимум 32 байта)";
    public final String INVALID_SECRET_KEY = "Некорректный секретный ключ";
    public final String UNAUTHORIZED = "Требуется аутентификация";
    public final String ACCESS_DENIED = "Доступ запрещён";
    public final String INVALID_ACCESS_KEY = "Неверный ключ доступа";
    public final String HASH_ALGORITHM_UNAVAILABLE = "Алгоритм хэширования недоступен";
    public final String RATE_LIMIT_EXCEEDED = "Превышен лимит запросов, попробуйте позже";
    public final String DEMO_SESSION_LIMIT_EXCEEDED = "Демо-лимит сессий исчерпан для режима: ";
    public final String DEMO_QUESTION_LIMIT_EXCEEDED = "Демо-лимит вопросов исчерпан для режима: ";
    public final String DEMO_SESSION_LENGTH_NOT_ALLOWED = "Роли DEMO доступна только длина сессии SHORT, запрошена: ";
}
