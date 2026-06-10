package com.aijavamentor.ai_client;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.concurrent.CompletableFuture;

/**
 * Интерфейс AI клиента для взаимодействия с языковыми моделями.
 * Поддерживает генерацию вопросов и оценку ответов (синхронную и стриминговую).
 */
public interface AiClient {

    String generateQuestions(String topicName, int count);

    String evaluateAnswerSync(AiEvaluationRequest request);

    CompletableFuture<String> evaluateAnswerStream(AiEvaluationRequest request, SseEmitter emitter);
}