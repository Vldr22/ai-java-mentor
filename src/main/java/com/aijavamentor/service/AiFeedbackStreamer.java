package com.aijavamentor.service;

import com.aijavamentor.ai_client.AiClient;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.dto.request.SubmitAnswerRequest;
import com.aijavamentor.strategy.StreamingStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.function.BiFunction;

/**
 * Общая SSE-инфраструктура для стримингового фидбека AI по ответу пользователя.
 * Не зависит от {@link com.aijavamentor.domain.enums.LearningMode} — режим передаёт
 * свою {@link StreamingStrategy}, стример только гоняет SSE и сообщает о завершении.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiFeedbackStreamer {

    private static final long SSE_TIMEOUT_MS = 180_000L;
    private static final String FIELD_SESSION_COMPLETED = "sessionCompleted";
    private static final String EVENT_COMPLETE = "complete";

    private final AiClient aiClient;

    /**
     * Запускает стриминговый фидбек по ответу. Возвращает SseEmitter немедленно —
     * стриминг, сохранение и отправка финального события выполняются асинхронно
     * в виртуальном потоке.
     *
     * @param strategy   стриминговая способность режима
     * @param request    ответ пользователя
     * @param question   вопрос, на который отвечают
     * @param session    текущая сессия
     * @param onComplete вызывается после сохранения ответа; возвращает признак
     *                    завершения сессии для финального SSE-события
     * @return SseEmitter для стриминга ответа клиенту
     */
    public <T extends SubmitAnswerRequest> SseEmitter stream(
            StreamingStrategy<T> strategy, T request, Question question, Session session,
            BiFunction<Answer, Session, Boolean> onComplete) {
        log.debug("Starting answer stream for session: {}, question: {}",
                session.getId(), request.questionId());
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT_MS);

        aiClient.generateFeedbackStream(strategy.toFeedbackRequest(request, question), emitter)
                .thenAccept(fullText -> {
                    Answer answer = strategy.processStreamed(request, question, session, fullText);
                    boolean sessionCompleted = onComplete.apply(answer, session);
                    sendCompleteEvent(emitter, session.getId(), sessionCompleted);
                })
                .exceptionally(e -> {
                    log.error("Stream processing failed for session: {}", session.getId(), e);
                    emitter.completeWithError(e);
                    return null;
                });

        return emitter;
    }

    private void sendCompleteEvent(SseEmitter emitter, String sessionId, boolean sessionCompleted) {
        try {
            emitter.send(SseEmitter.event()
                    .name(EVENT_COMPLETE)
                    .data(Map.of(FIELD_SESSION_COMPLETED, sessionCompleted)));
            emitter.complete();
            log.debug("Stream completed for session: {}, sessionCompleted: {}", sessionId, sessionCompleted);
        } catch (Exception e) {
            log.error("Error sending complete event for session: {}", sessionId, e);
            emitter.completeWithError(e);
        }
    }
}