package com.aijavamentor.ai_client;

import com.aijavamentor.domain.enums.ContentType;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.concurrent.CompletableFuture;

/**
 * Интерфейс AI клиента для взаимодействия с языковыми моделями.
 * Поддерживает генерацию вопросов и генерацию фидбека по ответам (синхронную и стриминговую).
 */
public interface AiClient {

    String generateQuestions(String topicName, ContentType contentType, int count);

    String generateFeedbackSync(AiFeedbackRequest request);

    CompletableFuture<String> generateFeedbackStream(AiFeedbackRequest request, SseEmitter emitter);
}