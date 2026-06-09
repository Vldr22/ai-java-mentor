package com.aijavamentor.ai_client;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.concurrent.CompletableFuture;

/**
 * Интерфейс AI клиента для взаимодействия с языковыми моделями.
 * Поддерживает генерацию вопросов и стриминговую оценку ответов.
 */
public interface AiClient {

    String generateQuestions(String topicName, int count);

    String evaluateAnswerSync(String question, String userAnswer);

    CompletableFuture<String> evaluateAnswerStream(String question, String userAnswer, SseEmitter emitter);
}

