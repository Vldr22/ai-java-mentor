package com.aijavamentor.streaming;

import com.aijavamentor.client.AiClient;
import com.aijavamentor.client.AiFeedbackRequest;
import com.aijavamentor.properties.StreamingProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

/**
 * SSE-инфраструктура для стримингового фидбека. Mode-agnostic: получает готовый
 * {@link AiFeedbackRequest} и колбэк завершения, гоняет SSE и шлёт финальное событие.
 * Работа со стратегией и доменом — на стороне вызывающего.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiFeedbackStreamer {

    private static final String FIELD_SESSION_COMPLETED = "sessionCompleted";
    private static final String EVENT_COMPLETE = "complete";

    private final AiClient aiClient;
    private final StreamingProperties properties;

    /**
     * Запускает стриминговый фидбек: отдельные куски текста уходят по мере генерации, по
     * завершении вызывается {@code onComplete} и шлётся финальное событие.
     * Возвращает SseEmitter немедленно — обработка асинхронная. {@code sessionId} — для логов.
     */
    public SseEmitter stream(String sessionId, AiFeedbackRequest request, FeedbackCompletion onComplete) {
        log.debug("Starting feedback stream for session: {}", sessionId);
        SseEmitter emitter = new SseEmitter(properties.sseTimeoutMs());

        aiClient.generateFeedbackStream(request, chunk -> sendChunk(emitter, chunk))
                .thenAccept(fullText -> {
                    boolean sessionCompleted = onComplete.apply(fullText);
                    sendCompleteEvent(emitter, sessionId, sessionCompleted);
                })
                .exceptionally(e -> {
                    log.error("Feedback stream failed for session: {}", sessionId, e);
                    emitter.completeWithError(e);
                    return null;
                });

        return emitter;
    }

    /**
     * Отправляет очередной кусок текста клиенту. При сбое доставки (клиент отключился)
     * бросает {@link UncheckedIOException} — это прерывает стрим и останавливает генерацию,
     * а не продолжает слать в мёртвый emitter.
     */
    private void sendChunk(SseEmitter emitter, String chunk) {
        try {
            emitter.send(SseEmitter.event().data(chunk));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void sendCompleteEvent(SseEmitter emitter, String sessionId, boolean sessionCompleted) {
        try {
            emitter.send(SseEmitter.event()
                    .name(EVENT_COMPLETE)
                    .data(Map.of(FIELD_SESSION_COMPLETED, sessionCompleted)));
            emitter.complete();
            log.debug("Feedback stream completed for session: {}, sessionCompleted: {}", sessionId, sessionCompleted);
        } catch (IOException e) {
            log.error("Error sending complete event for session: {}", sessionId, e);
            emitter.completeWithError(e);
        }
    }
}
