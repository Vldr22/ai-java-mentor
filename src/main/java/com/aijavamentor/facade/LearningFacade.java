package com.aijavamentor.facade;

import com.aijavamentor.client.resilience.AiCircuitBreakerGuard;
import com.aijavamentor.client.AiFeedbackRequest;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.SessionStatus;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.domain.enums.UserRole;
import com.aijavamentor.dto.internal.RecordedAnswer;
import com.aijavamentor.dto.internal.RequesterContext;
import com.aijavamentor.dto.request.SubmitAnswerRequest;
import com.aijavamentor.dto.response.AnswerResponse;
import com.aijavamentor.dto.response.AnsweredQuestionSummary;
import com.aijavamentor.dto.response.QuestionResponse;
import com.aijavamentor.dto.response.SessionResponse;
import com.aijavamentor.dto.response.SessionResultResponse;
import com.aijavamentor.exception.InvalidLearningRequestException;
import com.aijavamentor.exception.InvalidSessionStateException;
import com.aijavamentor.properties.SessionLengthProperties;
import com.aijavamentor.service.QuestionPoolService;
import com.aijavamentor.streaming.AiFeedbackStreamer;
import com.aijavamentor.streaming.FeedbackCompletion;
import com.aijavamentor.service.AnswerService;
import com.aijavamentor.service.BudgetService;
import com.aijavamentor.service.DemoLimitService;
import com.aijavamentor.service.MappingService;
import com.aijavamentor.service.QuestionService;
import com.aijavamentor.service.SessionService;
import com.aijavamentor.strategy.LearningModeStrategy;
import com.aijavamentor.strategy.StreamingStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Фасад процесса обучения. Владеет инвариантным жизненным циклом сессии,
 * делегируя зависящие от режима шаги в {@link LearningModeStrategy}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LearningFacade {

    private final QuestionService questionService;
    private final QuestionPoolService questionPoolService;
    private final SessionService sessionService;
    private final AnswerService answerService;
    private final MappingService mappingService;
    private final AiFeedbackStreamer feedbackStreamer;
    private final SessionLengthProperties sessionLengthProperties;
    private final DemoLimitService demoLimitService;
    private final BudgetService budgetService;
    private final AiCircuitBreakerGuard circuitBreakerGuard;
    private final Map<LearningMode, LearningModeStrategy<?>> learningStrategies;

    /**
     * Создаёт сессию; вопросы готовятся отдельным шагом.
     */
    public SessionResponse startSession(TopicName topicName, LearningMode mode,
                                        SessionLength sessionLength, RequesterContext requester) {
        log.debug("Starting session — topic: {}, mode: {}, sessionLength: {}", topicName, mode, sessionLength);

        questionPoolService.enforceSupported(topicName, mode.getContentType());

        if (requester.role() == UserRole.DEMO) {
            demoLimitService.enforceSessionLimit(requester.ownerId(), mode);
            demoLimitService.enforceLengthLimit(sessionLength);
        }

        Session session = sessionService.startSession(topicName, mode, sessionLength, requester.ownerId());
        return mappingService.toSessionResponse(session);
    }

    /**
     * Состояние сессии без сайд-эффектов: страница восстанавливает по нему прогресс после перезагрузки.
     */
    public SessionResponse getSession(String sessionId, String ownerId) {
        return mappingService.toSessionResponse(sessionService.getSession(sessionId, ownerId));
    }

    /**
     * Подбирает вопросы для новой сессии. При повторном запросе возвращает сохранённый прогресс.
     */
    public SessionResponse prepareSession(String sessionId, String ownerId) {
        log.debug("Preparing session: {}", sessionId);
        Session session = sessionService.getSession(sessionId, ownerId);
        if (session.getStatus() != SessionStatus.CREATED) {
            if (session.getQuestionIds() == null) {
                throw InvalidSessionStateException.notPrepared(sessionId);
            }
            return mappingService.toSessionResponse(session);
        }

        ContentType contentType = session.getMode().getContentType();
        int maxQuestions = sessionLengthProperties.maxQuestions(session.getSessionLength(), contentType);

        List<String> questionIds = questionService.prepareSessionQuestions(
                session.getTopicName(), contentType, maxQuestions);
        Session activated = sessionService.activateSession(sessionId, ownerId, questionIds);
        return mappingService.toSessionResponse(activated);
    }

    /**
     * Следующий вопрос сессии.
     */
    public QuestionResponse getNextQuestion(String sessionId, String ownerId) {
        Session session = sessionService.getSession(sessionId, ownerId);
        return mappingService.toQuestionResponse(
                questionService.getQuestionForSession(session),
                session.getMode()
        );
    }

    /**
     * Завершает сессию: считает итоговый балл и обновляет статистику темы.
     */
    public SessionResultResponse finishSession(String sessionId, String ownerId) {
        log.debug("Finishing session: {}", sessionId);
        Session session = sessionService.getSession(sessionId, ownerId);
        List<Answer> answers = answerService.getAnswersBySessionId(sessionId);
        double averageScore = strategyFor(session.getMode()).averageScore(answers);

        Session finished = sessionService.finishSession(session, averageScore);
        List<AnsweredQuestionSummary> summaries = buildAnswerSummaries(finished, answers);
        return mappingService.toSessionResultResponse(finished, summaries);
    }

    /**
     * Обрабатывает ответ пользователя.
     *
     * @throws InvalidLearningRequestException если режим запроса не совпадает с режимом сессии
     */
    public AnswerResponse submitAnswer(String sessionId, SubmitAnswerRequest request, String ownerId) {
        Session session = sessionService.getSession(sessionId, ownerId);
        Question question = questionService.getQuestionById(request.questionId());
        ensureModeMatches(session, request);

        Answer answer = strategyFor(session.getMode()).process(request, question, session);
        Session processing = sessionService.beginAnswer(session, request.questionId());
        RecordedAnswer recorded = withCancellation(processing, () -> answerService.recordAnswer(processing, answer));
        return mappingService.toAnswerResponse(recorded.answer(), recorded.sessionCompleted());
    }

    /**
     * Запускает стриминговый фидбек по ответу — только для режимов, чья стратегия
     * реализует {@link StreamingStrategy}.
     *
     * @throws InvalidLearningRequestException если режим сессии не поддерживает стриминг
     */
    public SseEmitter submitAnswerStream(String sessionId, SubmitAnswerRequest request, RequesterContext requester) {
        Session session = sessionService.getSession(sessionId, requester.ownerId());
        Question question = questionService.getQuestionById(request.questionId());
        ensureModeMatches(session, request);

        if (requester.role() == UserRole.DEMO) {
            demoLimitService.enforceAnswerLimit(requester.ownerId(), session.getMode());
        }

        budgetService.enforceBudget();
        circuitBreakerGuard.enforceAvailability();

        LearningModeStrategy<?> strategy = learningStrategies.get(session.getMode());

        if (!(strategy instanceof StreamingStrategy<?> streamingCandidate)) {
            throw InvalidLearningRequestException.streamingNotSupported(session.getMode());
        }

        StreamingStrategy<SubmitAnswerRequest> streaming = castStreaming(streamingCandidate);
        AiFeedbackRequest feedbackRequest = streaming.toFeedbackRequest(request, question);

        Session processing = sessionService.beginAnswer(session, request.questionId());
        FeedbackCompletion completion = new FeedbackCompletion(fullText -> {
            Answer answer = streaming.processStreamed(request, question, processing, fullText);
            return answerService.recordAnswer(processing, answer).sessionCompleted();
        }, failure -> cancelAttempt(processing, failure));

        return withCancellation(processing, () -> feedbackStreamer.stream(sessionId, feedbackRequest, completion));
    }

    private <T> T withCancellation(Session processing, Supplier<T> operation) {
        try {
            return operation.get();
        } catch (RuntimeException failure) {
            cancelAttempt(processing, failure);
            throw failure;
        }
    }

    private void cancelAttempt(Session processing, Throwable failure) {
        try {
            sessionService.cancelAnswer(processing);
        } catch (RuntimeException cancellationFailure) {
            failure.addSuppressed(cancellationFailure);
            log.error("Failed to release answer attempt for session {}", processing.getId(), cancellationFailure);
        }
    }

    /**
     * Собирает сводку отвеченных вопросов для итогов сессии.
     * Порядок сохраняется по questionIds сессии (репозиторий ответов его не гарантирует);
     * балл по каждому вопросу нормализует стратегия режима через {@code answerScore} —
     * единая шкала 0-10 для всех режимов. Вопросы без ответа отфильтровываются.
     */
    private List<AnsweredQuestionSummary> buildAnswerSummaries(Session session, List<Answer> answers) {
        LearningModeStrategy<SubmitAnswerRequest> strategy = strategyFor(session.getMode());
        Map<String, Answer> answerByQuestionId = answers.stream()
                .collect(Collectors.toMap(Answer::getQuestionId, Function.identity()));
        return session.getQuestionIds().stream()
                .map(answerByQuestionId::get)
                .filter(Objects::nonNull)
                .map(answer -> toSummary(answer, strategy))
                .toList();
    }

    private AnsweredQuestionSummary toSummary(Answer answer, LearningModeStrategy<SubmitAnswerRequest> strategy) {
        int score = strategy.answerScore(answer);
        Question question = questionService.getQuestionById(answer.getQuestionId());
        return mappingService.toAnsweredQuestionSummary(question, score);
    }

    private void ensureModeMatches(Session session, SubmitAnswerRequest request) {
        if (session.getMode() != request.mode()) {
            throw InvalidLearningRequestException.modeMismatch(session.getMode(), request.mode());
        }
    }

    /**
     * Каст безопасен: ключ Map равен {@link LearningModeStrategy#mode()} стратегии,
     * значит тип запроса совпадает с {@code T}.
     */
    @SuppressWarnings("unchecked")
    private LearningModeStrategy<SubmitAnswerRequest> strategyFor(LearningMode mode) {
        return (LearningModeStrategy<SubmitAnswerRequest>) learningStrategies.get(mode);
    }

    /**
     * Каст безопасен по тому же инварианту, что {@link #strategyFor}.
     */
    @SuppressWarnings("unchecked")
    private StreamingStrategy<SubmitAnswerRequest> castStreaming(StreamingStrategy<?> streaming) {
        return (StreamingStrategy<SubmitAnswerRequest>) streaming;
    }
}
