package com.aijavamentor.facade;

import com.aijavamentor.constants.SuccessMessages;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.internal.AnswerContext;
import com.aijavamentor.dto.request.SubmitAnswerRequest;
import com.aijavamentor.dto.response.AnswerResponse;
import com.aijavamentor.dto.response.QuestionResponse;
import com.aijavamentor.dto.response.SessionResponse;
import com.aijavamentor.service.*;
import com.aijavamentor.strategy.AnswerProcessor;
import com.aijavamentor.strategy.ScoreCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

/**
 * Фасад для управления процессом обучения.
 * Единая точка входа для контроллеров.
 * Координирует сервисы, процессоры и калькуляторы баллов.
 * Не содержит бизнес-логики — делегирует в соответствующие компоненты.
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
    private final QuizStreamingService quizStreamingService;
    private final Map<LearningMode, ScoreCalculator> scoreCalculatorMap;
    private final Map<LearningMode, AnswerProcessor> answerProcessorMap;

    /**
     * Создаёт новую сессию обучения. Возвращает sessionId немедленно.
     */
    public SessionResponse startSession(TopicName topicName, LearningMode mode, SessionLength sessionLength) {
        log.debug("Starting session: topic={}, mode={}, sessionLength={}", topicName, mode, sessionLength);
        Session session = sessionService.startSession(topicName, mode, sessionLength);
        return mappingService.toSessionResponse(session, SuccessMessages.SESSION_STARTED);
    }

    /**
     * Подготавливает уникальный список вопросов для сессии.
     * Вызывается отдельно после создания сессии — может занять время при генерации батча.
     */
    public SessionResponse prepareSession(String sessionId) {
        log.debug("Preparing session: {}", sessionId);
        Session session = sessionService.getSession(sessionId);
        List<String> questionIds = questionService.prepareSessionQuestions(
                session.getTopicName(),
                session.getSessionLength().getMaxQuestions()
        );
        sessionService.setQuestionIds(sessionId, questionIds);
        return mappingService.toSessionResponse(session, SuccessMessages.SESSION_PREPARED);
    }

    /**
     * Возвращает следующий вопрос в рамках сессии.
     */
    public QuestionResponse getNextQuestion(String sessionId) {
        Session session = sessionService.getSession(sessionId);
        return mappingService.toQuestionResponse(
                questionService.getQuestionForSession(session),
                session.getMode()
        );
    }

    /**
     * Завершает сессию и считает итоговый результат.
     * Обновляет статистику по теме.
     */
    public SessionResponse finishSession(String sessionId) {
        log.debug("Finishing session: {}", sessionId);
        Session session = sessionService.getSession(sessionId);
        List<Answer> answers = answerService.getAnswersBySessionId(sessionId);
        ScoreCalculator calculator = scoreCalculatorMap.get(session.getMode());
        double averageScore = calculator.calculateAverageScore(answers);

        Session finished = sessionService.finishSession(sessionId, averageScore);
        topicStatsService.updateStats(
                session.getTopicName(),
                finished.getTotalQuestions(),
                averageScore
        );
        return mappingService.toSessionResponse(finished, SuccessMessages.SESSION_FINISHED);
    }

    /**
     * Сохраняет ответ пользователя и возвращает результат.
     */
    public AnswerResponse submitAnswer(String sessionId, SubmitAnswerRequest request) {
        Session session = sessionService.getSession(sessionId);
        Question question = questionService.getQuestionById(request.questionId());

        AnswerContext context = new AnswerContext(
                sessionId,
                session.getTopicName().name(),
                request.questionId(),
                question.getContent(),
                request.userAnswer(),
                request.selfEvaluation()
        );

        AnswerProcessor processor = answerProcessorMap.get(session.getMode());
        Answer answer = processor.process(context);

        questionService.updateQuestionStats(
                request.questionId(),
                session.getTopicName().name(),
                answer.getScore() != null ? answer.getScore() : 0,
                request.userAnswer()
        );

        sessionService.incrementTotalQuestions(sessionId);
        Session updated = sessionService.getSession(sessionId);
        boolean sessionCompleted = sessionService.isSessionCompleted(updated);
        return mappingService.toAnswerResponse(answer, sessionCompleted);
    }

    /**
     * Запускает стриминговую оценку ответа пользователя в режиме QUIZ.
     */
    public SseEmitter submitAnswerStream(String sessionId, SubmitAnswerRequest request) {
        Session session = sessionService.getSession(sessionId);
        Question question = questionService.getQuestionById(request.questionId());
        AnswerContext context = new AnswerContext(
                sessionId,
                session.getTopicName().name(),
                request.questionId(),
                question.getContent(),
                request.userAnswer(),
                request.selfEvaluation()
        );
        return quizStreamingService.streamAnswer(context);
    }
}