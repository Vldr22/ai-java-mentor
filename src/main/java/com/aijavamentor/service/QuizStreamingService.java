package com.aijavamentor.service;

import com.aijavamentor.ai_client.AiClient;
import com.aijavamentor.ai_client.AiEvaluationRequest;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.dto.internal.AnswerContext;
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
    private final SessionService sessionService;
    private final QuestionService questionService;
    private final QuizAnswerProcessor quizAnswerProcessor;

    /**
     * Запускает стриминговую оценку ответа пользователя в режиме QUIZ.
     * Возвращает SseEmitter немедленно — стриминг, сохранение и отправка
     * финального события выполняются асинхронно в виртуальном потоке.
     *
     * @param context контекст ответа пользователя
     * @return SseEmitter для стриминга ответа клиенту
     */
    public SseEmitter streamAnswer(AnswerContext context) {
        log.debug("Starting answer stream for session: {}, question: {}",
                context.sessionId(), context.questionId());
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT_MS);

        aiClient.evaluateAnswerStream(
                        new AiEvaluationRequest(context.questionContent(), context.userAnswer(), LearningMode.QUIZ),
                        emitter)
                .thenAccept(fullText -> handleStreamComplete(context, fullText, emitter))
                .exceptionally(e -> {
                    log.error("Stream processing failed for session: {}", context.sessionId(), e);
                    emitter.completeWithError(e);
                    return null;
                });

        return emitter;
    }

    private void handleStreamComplete(AnswerContext context, String fullText, SseEmitter emitter) {
        Answer answer = quizAnswerProcessor.processStream(context, fullText);
        questionService.updateQuestionStats(
                context.questionId(),
                context.topicName(),
                answer.getScore() != null ? answer.getScore() : 0,
                context.userAnswer()
        );
        sessionService.incrementTotalQuestions(context.sessionId());
        Session session = sessionService.getSession(context.sessionId());
        boolean sessionCompleted = sessionService.isSessionCompleted(session);
        sendCompleteEvent(emitter, context.sessionId(), sessionCompleted);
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