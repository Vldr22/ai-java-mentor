package com.aijavamentor.streaming;

import com.aijavamentor.client.AiClient;
import com.aijavamentor.client.AiFeedbackRequest;
import com.aijavamentor.constants.ErrorMessages;
import com.aijavamentor.dto.CommonResponse;
import com.aijavamentor.dto.response.FeedbackChunkResponse;
import com.aijavamentor.dto.response.FeedbackCompleteResponse;
import com.aijavamentor.properties.StreamingProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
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

    private static final String EVENT_COMPLETE = "complete";
    private static final String EVENT_ERROR = "error";

    private final AiClient aiClient;
    private final StreamingProperties properties;

    /**
     * Обрабатывает результат независимо от подключения клиента. Ошибка доставки
     * финального события не отменяет успешно обработанный ответ.
     */
    public SseEmitter stream(String sessionId, AiFeedbackRequest request, FeedbackCompletion completion) {
        log.debug("Starting feedback stream for session: {}", sessionId);
        SseEmitter emitter = new SseEmitter(properties.sseTimeoutMs());
        AtomicBoolean clientGone = new AtomicBoolean(false);

        aiClient.generateFeedbackStream(request, chunk -> sendChunk(emitter, chunk, clientGone))
                .thenApply(completion.onSuccess())
                .whenComplete((sessionCompleted, failure) -> {
                    if (failure != null) {
                        completion.onFailure().accept(failure);
                        log.error("Feedback stream failed for session: {}", sessionId, failure);
                        if (!clientGone.get()) {
                            sendErrorEvent(emitter, sessionId);
                        }
                    } else if (!clientGone.get()) {
                        sendCompleteEvent(emitter, sessionId, sessionCompleted);
                    }
                });

        return emitter;
    }

    /**
     * Отправляет очередной кусок частичного JSON клиенту. Обёртка вместо голого текста —
     * приёмник SSE срезает пробел после {@code data:}, и кусок терял бы ведущий.
     * При обрыве доставки помечает соединение мёртвым: генерация продолжается, ответ сохранится.
     */
    private void sendChunk(SseEmitter emitter, String chunk, AtomicBoolean clientGone) {
        if (clientGone.get()) {
            return;
        }

        try {
            emitter.send(SseEmitter.event().data(new FeedbackChunkResponse(chunk)));
        } catch (IOException | IllegalStateException e) {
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
                    .data(CommonResponse.error(ProblemDetail.forStatusAndDetail(
                            HttpStatus.INTERNAL_SERVER_ERROR, ErrorMessages.INTERNAL_SERVER_ERROR))));
            emitter.complete();
        } catch (IOException | IllegalStateException e) {
            log.debug("Client disconnected while sending error event for session: {}", sessionId);
            emitter.complete();
        }
    }

    private void sendCompleteEvent(SseEmitter emitter, String sessionId, boolean sessionCompleted) {
        try {
            emitter.send(SseEmitter.event()
                    .name(EVENT_COMPLETE)
                    .data(new FeedbackCompleteResponse(sessionCompleted)));
            emitter.complete();
            log.debug("Feedback stream completed for session: {}, sessionCompleted: {}", sessionId, sessionCompleted);
        } catch (IOException | IllegalStateException e) {
            log.error("Error sending complete event for session: {}", sessionId, e);
            emitter.complete();
        }
    }
}
