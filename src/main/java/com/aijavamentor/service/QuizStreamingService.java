package com.aijavamentor.service;

import com.aijavamentor.ai_client.AiClient;
import com.aijavamentor.domain.Session;
import com.aijavamentor.strategy.QuizAnswerProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

/**
 * Сервис для стриминговой оценки ответов в режиме QUIZ.
 * Координирует AI стриминг, парсинг фидбека и сохранение ответа.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuizStreamingService {

    private static final long SSE_TIMEOUT_MS = 180_000L;
    private static final String FIELD_SESSION_COMPLETED = "sessionCompleted";
    private static final String EVENT_COMPLETE = "complete";

    private final AiClient aiClient;
    private final QuestionService questionService;
    private final SessionService sessionService;
    private final QuizAnswerProcessor quizAnswerProcessor;

    /**
     * Запускает стриминговую оценку ответа пользователя в режиме QUIZ.
     * Возвращает SseEmitter немедленно — стриминг, сохранение и отправка
     * финального события выполняются асинхронно в виртуальном потоке.
     * По завершению отправляет событие {@code complete} с флагом завершения сессии.
     *
     * @param sessionId  идентификатор сессии
     * @param questionId идентификатор вопроса
     * @param userAnswer текст ответа пользователя
     * @return SseEmitter для стриминга ответа клиенту
     */
    public SseEmitter streamAnswer(String sessionId, String questionId, String userAnswer) {
        log.debug("Starting answer stream for session: {}, question: {}", sessionId, questionId);
        String questionContent = questionService.getQuestionById(questionId).getContent();
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT_MS);

        aiClient.evaluateAnswerStream(questionContent, userAnswer, emitter)
                .thenAccept(fullText -> handleStreamComplete(fullText, sessionId, questionId, userAnswer, emitter))
                .exceptionally(e -> {
                    log.error("Stream processing failed for session: {}", sessionId, e);
                    emitter.completeWithError(e);
                    return null;
                });

        return emitter;
    }

    private void handleStreamComplete(String fullText, String sessionId,
                                      String questionId, String userAnswer,
                                      SseEmitter emitter) {
        quizAnswerProcessor.processStream(sessionId, questionId, userAnswer, fullText);
        sessionService.incrementTotalQuestions(sessionId);
        Session session = sessionService.getSession(sessionId); // после инкремента
        boolean sessionCompleted = sessionService.isSessionCompleted(session);
        sendCompleteEvent(emitter, sessionId, sessionCompleted);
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
