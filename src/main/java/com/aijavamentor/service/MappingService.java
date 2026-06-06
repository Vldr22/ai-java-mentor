package com.aijavamentor.service;

import com.aijavamentor.constants.SuccessMessages;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.TopicStats;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.dto.response.AnswerResponse;
import com.aijavamentor.dto.response.QuestionResponse;
import com.aijavamentor.dto.response.SessionResponse;
import com.aijavamentor.dto.response.TopicStatsResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Сервис маппинга доменных объектов в DTO.
 * Централизует всю логику конвертации в одном месте.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MappingService {

    /**
     * Маппинг Session → SessionResponse.
     */
    public SessionResponse toSessionResponse(Session session, String message) {
        return new SessionResponse(
                session.getId(),
                session.getTopicName(),
                session.getMode(),
                session.getSessionLength(),
                session.getTotalQuestions(),
                session.getAverageScore(),
                message
        );
    }

    /**
     * Маппинг Question → QuestionResponse.
     * В FLASHCARD режиме возвращает referenceAnswer, в QUIZ — null.
     */
    public QuestionResponse toQuestionResponse(Question question, LearningMode mode) {
        String referenceAnswer = mode == LearningMode.FLASHCARD ? question.getReferenceAnswer() : null;
        return new QuestionResponse(
                question.getId(),
                question.getContent(),
                referenceAnswer
        );
    }

    /**
     * Маппинг Answer → AnswerResponse.
     */
    public AnswerResponse toAnswerResponse(Answer answer, boolean sessionCompleted) {
        return new AnswerResponse(
                answer.getId(),
                answer.getScore(),
                answer.getAiFeedback(),
                answer.getSelfEvaluation(),
                sessionCompleted,
                SuccessMessages.ANSWER_SAVED
        );
    }

    /**
     * Маппинг TopicStats → TopicStatsResponse.
     */
    public TopicStatsResponse toTopicStatsResponse(TopicStats stats) {
        return new TopicStatsResponse(
                stats.getTopicName(),
                stats.getTotalSessions(),
                stats.getTotalQuestions(),
                stats.getAverageScore(),
                stats.getLastPracticedAt()
        );
    }
}
