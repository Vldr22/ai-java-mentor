package com.aijavamentor.streaming;

import com.aijavamentor.client.AiClient;
import com.aijavamentor.client.AiFeedbackRequest;
import com.aijavamentor.constants.ErrorMessages;
import com.aijavamentor.properties.StreamingProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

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
    private static final String FIELD_ERROR_MESSAGE = "message";
    private static final String EVENT_COMPLETE = "complete";
    private static final String EVENT_ERROR = "error";

    private final AiClient aiClient;
    private final StreamingProperties properties;

    /**
     * Запускает стриминговый фидбек: куски частичного JSON уходят клиенту по мере генерации, по
     * завершении вызывается {@code onComplete} и шлётся финальное событие.
     * Возвращает SseEmitter немедленно — обработка асинхронная. {@code sessionId} — для логов.
     * При обрыве клиента генерация не прерывается: фидбек дописывается и сохраняется
     * ({@code onComplete}), просто доставка прекращается.
     */
    public SseEmitter stream(String sessionId, AiFeedbackRequest request, FeedbackCompletion onComplete) {
        log.debug("Starting feedback stream for session: {}", sessionId);
        SseEmitter emitter = new SseEmitter(properties.sseTimeoutMs());
        AtomicBoolean clientGone = new AtomicBoolean(false);

        aiClient.generateFeedbackStream(request, chunk -> sendChunk(emitter, chunk, clientGone))
                .thenAccept(fullText -> {
                    boolean sessionCompleted = onComplete.apply(fullText);

                    if (!clientGone.get()) {
                        sendCompleteEvent(emitter, sessionId, sessionCompleted);
                    }

                })
                .exceptionally(e -> {
                    log.error("Feedback stream failed for session: {}", sessionId, e);

                    if (!clientGone.get()) {
                        sendErrorEvent(emitter, sessionId);
                    }

                    return null;
                });

        return emitter;
    }

    /**
     * Отправляет очередной кусок частичного JSON клиенту. При сбое доставки (клиент отключился)
     * помечает соединение мёртвым и прекращает доставку — генерация при этом продолжается
     * и ответ будет сохранён. Без спама в логах: фиксируем обрыв один раз.
     */
    private void sendChunk(SseEmitter emitter, String chunk, AtomicBoolean clientGone) {
        if (clientGone.get()) {
            return;
        }

        try {
            emitter.send(SseEmitter.event().data(chunk));
        } catch (IOException e) {
            clientGone.set(true);
            log.debug("Client disconnected, delivery stopped (generation continues)");
        }
    }

    /**
     * Шлёт клиенту SSE-событие об ошибке и штатно завершает эмиттер. Обычный
     * {@code completeWithError} здесь не подходит: он инициирует async error dispatch обратно в
     * Spring MVC, который пытается записать JSON-тело в уже закреплённый {@code text/event-stream}
     * ответ и падает вторично — эмиттер должен сам довести соединение до конца.
     */
    private void sendErrorEvent(SseEmitter emitter, String sessionId) {
        try {
            emitter.send(SseEmitter.event()
                    .name(EVENT_ERROR)
                    .data(Map.of(FIELD_ERROR_MESSAGE, ErrorMessages.INTERNAL_SERVER_ERROR)));
            emitter.complete();
        } catch (IOException e) {
            log.debug("Client disconnected while sending error event for session: {}", sessionId);
            emitter.complete();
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
