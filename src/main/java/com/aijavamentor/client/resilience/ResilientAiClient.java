package com.aijavamentor.client.resilience;

import com.aijavamentor.client.AiClient;
import com.aijavamentor.client.AiFeedbackRequest;
import com.aijavamentor.domain.enums.ContentType;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Декоратор {@link AiClient}: добавляет circuit breaker и делегирует реальному клиенту провайдера.
 * Retry и тайм-ауты - на нижних слоях (Anthropic SDK и OkHttp); здесь только размыкание цепи
 * при массовом отказе провайдера, чтобы не долбить упавший сервис.
 */
@Primary
@Component
public class ResilientAiClient implements AiClient {

    public static final String CIRCUIT_BREAKER_NAME = "anthropic";

    private final AiClient delegate;

    public ResilientAiClient(@DelegateAiClient AiClient delegate) {
        this.delegate = delegate;
    }

    @Override
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME)
    public List<String> generateQuestions(String topicName, ContentType contentType, int count) {
        return delegate.generateQuestions(topicName, contentType, count);
    }

    @Override
    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME)
    public CompletableFuture<String> generateFeedbackStream(AiFeedbackRequest request, Consumer<String> onChunk) {
        return delegate.generateFeedbackStream(request, onChunk);
    }
}
