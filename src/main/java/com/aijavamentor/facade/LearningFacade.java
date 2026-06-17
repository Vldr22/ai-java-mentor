package com.aijavamentor.facade;

import com.aijavamentor.constants.SuccessMessages;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.internal.QuestionStatsUpdate;
import com.aijavamentor.dto.request.SubmitAnswerRequest;
import com.aijavamentor.dto.response.AnswerResponse;
import com.aijavamentor.dto.response.AnsweredQuestionSummary;
import com.aijavamentor.dto.response.QuestionResponse;
import com.aijavamentor.dto.response.SessionResponse;
import com.aijavamentor.dto.response.SessionResultResponse;
import com.aijavamentor.exception.LearningModeMismatchException;
import com.aijavamentor.exception.StreamingNotSupportedException;
import com.aijavamentor.service.*;
import com.aijavamentor.strategy.LearningModeStrategy;
import com.aijavamentor.strategy.StreamingStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Фасад для управления процессом обучения.
 * Единая точка входа для контроллеров.
 * Владеет инвариантным жизненным циклом сессии, делегируя зависящие от режима
 * шаги в {@link LearningModeStrategy}. Не содержит mode-специфичной логики.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LearningFacade {

    private final QuestionService questionService;
    private final SessionService sessionService;
    private final AnswerService answerService;
    private final MappingService mappingService;
    private final TopicStatsService topicStatsService;
    private final AiFeedbackStreamer feedbackStreamer;
    private final Map<LearningMode, LearningModeStrategy<?>> learningStrategies;

    /**
     * Создаёт новую сессию обучения. Возвращает sessionId немедленно,
     * без подготовки вопросов — см. {@link #prepareSession}.
     *
     * @param topicName     тема
     * @param mode          режим обучения
     * @param sessionLength длина сессии
     * @return созданная сессия
     */
    public SessionResponse startSession(TopicName topicName, LearningMode mode, SessionLength sessionLength) {
        log.debug("Starting session — topic: {}, mode: {}, sessionLength: {}", topicName, mode, sessionLength);
        Session session = sessionService.startSession(topicName, mode, sessionLength);
        return mappingService.toSessionResponse(session, SuccessMessages.SESSION_STARTED);
    }

    /**
     * Подготавливает уникальный список вопросов для сессии.
     * Вызывается отдельно после создания сессии — может занять время при генерации новых вопросов.
     *
     * @param sessionId идентификатор сессии
     * @return сессия с подготовленными вопросами
     */
    public SessionResponse prepareSession(String sessionId) {
        log.debug("Preparing session: {}", sessionId);
        Session session = sessionService.getSession(sessionId);
        List<String> questionIds = questionService.prepareSessionQuestions(
                session.getTopicName(),
                session.getMode().getContentType(),
                session.getSessionLength().getMaxQuestions(session.getMode().getContentType())
        );
        sessionService.setQuestionIds(sessionId, questionIds);
        return mappingService.toSessionResponse(session, SuccessMessages.SESSION_PREPARED);
    }

    /**
     * Возвращает следующий вопрос в рамках сессии.
     *
     * @param sessionId идентификатор сессии
     * @return следующий вопрос сессии
     */
    public QuestionResponse getNextQuestion(String sessionId) {
        Session session = sessionService.getSession(sessionId);
        return mappingService.toQuestionResponse(
                questionService.getQuestionForSession(session),
                session.getMode()
        );
    }

    /**
     * Завершает сессию, считает итоговый результат и обновляет статистику по теме.
     *
     * @param sessionId идентификатор сессии
     * @return завершённая сессия с итоговым баллом
     */
    public SessionResultResponse finishSession(String sessionId) {
        log.debug("Finishing session: {}", sessionId);
        Session session = sessionService.getSession(sessionId);
        List<Answer> answers = answerService.getAnswersBySessionId(sessionId);
        double averageScore = strategyFor(session.getMode()).averageScore(answers);

        Session finished = sessionService.finishSession(sessionId, averageScore);
        topicStatsService.updateStats(
                session.getTopicName(),
                session.getMode().getContentType(),
                finished.getTotalQuestions(),
                averageScore
        );

        List<AnsweredQuestionSummary> summaries = buildAnswerSummaries(session, answers);
        return mappingService.toSessionResultResponse(finished, summaries, SuccessMessages.SESSION_FINISHED);
    }

    /**
     * Обрабатывает ответ пользователя и возвращает результат.
     *
     * @param sessionId идентификатор сессии
     * @param request   ответ пользователя
     * @return результат обработки ответа
     * @throws LearningModeMismatchException если режим запроса не совпадает с режимом сессии
     */
    public AnswerResponse submitAnswer(String sessionId, SubmitAnswerRequest request) {
        Session session = sessionService.getSession(sessionId);
        Question question = questionService.getQuestionById(request.questionId());
        ensureModeMatches(session, request);

        Answer answer = strategyFor(session.getMode()).process(request, question, session);
        boolean sessionCompleted = recordAnswer(sessionId, session, answer);
        return mappingService.toAnswerResponse(answer, sessionCompleted);
    }

    /**
     * Запускает стриминговый фидбек по ответу. Поддерживается только режимами,
     * стратегия которых реализует {@link StreamingStrategy} (сейчас QUIZ).
     *
     * @param sessionId идентификатор сессии
     * @param request   ответ пользователя
     * @return SseEmitter для стриминга фидбека клиенту
     * @throws StreamingNotSupportedException если режим сессии не поддерживает стриминг
     * @throws LearningModeMismatchException  если режим запроса не совпадает с режимом сессии
     */
    public SseEmitter submitAnswerStream(String sessionId, SubmitAnswerRequest request) {
        Session session = sessionService.getSession(sessionId);
        Question question = questionService.getQuestionById(request.questionId());
        ensureModeMatches(session, request);

        LearningModeStrategy<?> strategy = learningStrategies.get(session.getMode());
        if (!(strategy instanceof StreamingStrategy<?> streamingCandidate)) {
            throw StreamingNotSupportedException.forMode(session.getMode());
        }
        return feedbackStreamer.stream(
                castStreaming(streamingCandidate), request, question, session,
                (answer, s) -> recordAnswer(sessionId, s, answer));
    }

    /**
     * Инвариантный хвост обработки ответа: статистика вопроса, инкремент счётчика
     * сессии и проверка завершения. Общий для синхронного и стримингового путей.
     */
    private boolean recordAnswer(String sessionId, Session session, Answer answer) {
        int score = answer.getScore() != null ? answer.getScore() : 0;
        questionService.updateQuestionStats(new QuestionStatsUpdate(
                answer.getQuestionId(),
                session.getTopicName().name(),
                session.getMode().getContentType(),
                score,
                answer.getUserAnswer()
        ));
        sessionService.incrementTotalQuestions(sessionId);
        Session updated = sessionService.getSession(sessionId);
        return sessionService.isSessionCompleted(updated);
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
                .filter(answerByQuestionId::containsKey)
                .map(questionId -> {
                    Answer answer = answerByQuestionId.get(questionId);
                    int score = strategy.answerScore(answer);
                    Question question = questionService.getQuestionById(questionId);
                    return mappingService.toAnsweredQuestionSummary(question, score);
                })
                .toList();
    }

    private void ensureModeMatches(Session session, SubmitAnswerRequest request) {
        if (session.getMode() != request.mode()) {
            throw LearningModeMismatchException.forModes(session.getMode(), request.mode());
        }
    }

    /**
     * Достаёт стратегию по режиму. Каст безопасен по инварианту регистрации:
     * ключ Map равен {@link LearningModeStrategy#mode()} стратегии, поэтому реальный
     * тип запроса всегда совпадает с {@code T} стратегии (Effective Java, Item 33).
     */
    @SuppressWarnings("unchecked")
    private LearningModeStrategy<SubmitAnswerRequest> strategyFor(LearningMode mode) {
        return (LearningModeStrategy<SubmitAnswerRequest>) learningStrategies.get(mode);
    }

    /**
     * Каст безопасен по тому же инварианту, что {@link #strategyFor}: стратегия
     * получена по ключу режима, реальный тип запроса всегда совпадает с {@code T}.
     */
    @SuppressWarnings("unchecked")
    private StreamingStrategy<SubmitAnswerRequest> castStreaming(StreamingStrategy<?> streaming) {
        return (StreamingStrategy<SubmitAnswerRequest>) streaming;
    }
}
