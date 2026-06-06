package com.aijavamentor.facade;

import com.aijavamentor.constants.SuccessMessages;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.TopicName;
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
    private final Map<LearningMode, ScoreCalculator> scoreCalculatorMap;
    private final Map<LearningMode, AnswerProcessor> answerProcessorMap;

    /**
     * Стартует новую сессию обучения.
     */
    public SessionResponse startSession(TopicName topicName, LearningMode mode, SessionLength sessionLength) {
        log.debug("Starting session: topic={}, mode={}, sessionLength={}", topicName, mode, sessionLength);
        Session session = sessionService.startSession(topicName, mode, sessionLength);
        return mappingService.toSessionResponse(session, SuccessMessages.SESSION_STARTED);
    }

    /**
     * Возвращает следующий вопрос в рамках сессии.
     */
    public QuestionResponse getNextQuestion(String sessionId) {
        Session session = sessionService.getSession(sessionId);
        return mappingService.toQuestionResponse(
                questionService.getNextQuestion(session.getTopicName()),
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
     * В режиме QUIZ обновляет лучший результат для вопроса.
     * Возвращает флаг завершения сессии если достигнут лимит вопросов.
     *
     * @param sessionId идентификатор сессии
     * @param request   запрос с ответом пользователя
     * @return ответ с результатом оценки и флагом завершения сессии
     */
    public AnswerResponse submitAnswer(String sessionId, SubmitAnswerRequest request) {
        Session session = sessionService.getSession(sessionId);
        AnswerProcessor processor = answerProcessorMap.get(session.getMode());
        Answer answer = processor.process(
                sessionId,
                request.questionId(),
                request.userAnswer(),
                request.selfEvaluation()
        );

        sessionService.incrementTotalQuestions(sessionId);

        if (session.getMode() == LearningMode.QUIZ) {
            questionService.updateBestScore(
                    request.questionId(),
                    answer.getScore(),
                    request.userAnswer()
            );
        }

        boolean sessionCompleted = session.getTotalQuestions() + 1 >= session.getSessionLength().getMaxQuestions();
        return mappingService.toAnswerResponse(answer, sessionCompleted);
    }

}