package com.aijavamentor.ai_client;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Интерфейс AI клиента для взаимодействия с языковыми моделями.
 * Поддерживает генерацию вопросов и стриминговую оценку ответов.
 */
public interface AiClient {

    /**
     * Генерирует батч вопросов по теме за один API запрос.
     *
     * @param topicName название темы
     * @param count     количество вопросов
     * @return список вопросов
     */
    List<String> generateQuestions(String topicName, int count);


    /**
     * Оценивает ответ пользователя синхронно.
     *
     * @param question   текст вопроса
     * @param userAnswer ответ пользователя
     * @return JSON строка с оценкой и фидбеком
     */
    String evaluateAnswerSync(String question, String userAnswer);

    /**
     * Оценивает ответ пользователя в режиме стриминга.
     * Пишет дельты текста в emitter по мере генерации.
     * Возвращает полный накопленный текст по завершению стрима.
     *
     * @param question   текст вопроса
     * @param userAnswer ответ пользователя
     * @param emitter    SSE emitter для отправки данных клиенту
     * @return полный текст ответа AI
     */
    CompletableFuture<String> evaluateAnswerStream(String question, String userAnswer, SseEmitter emitter);
}

