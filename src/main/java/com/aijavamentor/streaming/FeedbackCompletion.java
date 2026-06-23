package com.aijavamentor.streaming;

/**
 * Завершение стримингового фидбека: по полному накопленному тексту сохраняет ответ
 * и возвращает признак завершения сессии.
 */
@FunctionalInterface
public interface FeedbackCompletion {

    boolean apply(String fullText);

}