package com.aijavamentor.domain.enums;

/**
 * Тип контента вопроса. Не равен режиму обучения:
 * THEORY обслуживает QUIZ и FLASHCARD, CODE_REVIEW — режим ревью кода.
 * Пул вопросов определяется по паре (topicName + contentType).
 */
public enum ContentType {
    THEORY,
    CODE_REVIEW
}