package com.aijavamentor.service;

import com.aijavamentor.constants.SuccessMessages;
import com.aijavamentor.domain.AiFeedback;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.TopicStats;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.dto.response.AiFeedbackResponse;
import com.aijavamentor.dto.response.AnswerResponse;
import com.aijavamentor.dto.response.AnsweredQuestionSummary;
import com.aijavamentor.dto.response.QuestionResponse;
import com.aijavamentor.dto.response.SessionResponse;
import com.aijavamentor.dto.response.SessionResultResponse;
import com.aijavamentor.dto.response.TopicStatsResponse;
import com.aijavamentor.utils.ScoreCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Сервис маппинга доменных объектов в DTO.
 * Централизует всю логику конвертации в одном месте.
 */
@Service
@RequiredArgsConstructor
public class MappingService {

    /**
     * Маппинг Session → SessionResponse.
     */
    public SessionResponse toSessionResponse(Session session, String message) {
        return new SessionResponse(
                session.getId(),
                session.getTopicName().name(),
                session.getMode(),
                session.getSessionLength(),
                session.getTotalQuestions(),
                session.getAverageScore(),
                message
        );
    }

    /**
     * Маппинг Session + ответов → SessionResultResponse.
     */
    public SessionResultResponse toSessionResultResponse(Session session,
                                                         List<AnsweredQuestionSummary> answers,
                                                         String message) {
        return new SessionResultResponse(
                session.getId(),
                session.getTopicName().name(),
                session.getMode(),
                session.getSessionLength(),
                session.getTotalQuestions(),
                session.getAverageScore(),
                message,
                answers
        );
    }

    /**
     * Маппинг Question + нормализованный балл → AnsweredQuestionSummary.
     * Балл считает стратегия режима через {@code answerScore} — едина валюта 0-10 для всех режимов.
     */
    public AnsweredQuestionSummary toAnsweredQuestionSummary(Question question, int score) {
        return new AnsweredQuestionSummary(
                question.getId(),
                question.getContent(),
                score
        );
    }

    /**
     * Маппинг Question → QuestionResponse.
     * В FLASHCARD режиме эталоном служит лучший ответ из пула ({@code bestAnswer}) —
     * реальный ответ, который оценен AI-оценкой ≥ exemplaryMinScore;
     * Пока пул не накопил такой ответ, эталон null — фронт показывает заглушку.
     */
    public QuestionResponse toQuestionResponse(Question question, LearningMode mode) {
        String referenceAnswer = mode == LearningMode.FLASHCARD ? question.getBestAnswer() : null;
        return new QuestionResponse(
                question.getId(),
                question.getContent(),
                question.getContentType(),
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
                toAiFeedbackResponse(answer.getAiFeedback()),
                answer.getSelfEvaluation(),
                sessionCompleted,
                SuccessMessages.ANSWER_SAVED
        );
    }

    /**
     * Маппинг AiFeedback → AiFeedbackResponse.
     * Возвращает null для FLASHCARD-ответов, где AI фидбек не заполняется.
     */
    private AiFeedbackResponse toAiFeedbackResponse(AiFeedback feedback) {
        if (feedback == null) {
            return null;
        }
        List<AiFeedbackResponse.ExplanationBlock> explanation = feedback.explanation() == null
                ? null
                : feedback.explanation().stream()
                        .map(block -> new AiFeedbackResponse.ExplanationBlock(
                                block.type(), block.content(), block.language()))
                        .toList();
        return new AiFeedbackResponse(feedback.score(), feedback.feedback(), explanation);
    }

    /**
     * Маппинг TopicStats → TopicStatsResponse.
     * Средний балл считается на лету из totalScore/totalSessions — не хранится в БД.
     */
    public TopicStatsResponse toTopicStatsResponse(TopicStats stats) {
        return new TopicStatsResponse(
                stats.getTopicName(),
                stats.getContentType(),
                stats.getTotalSessions(),
                stats.getTotalQuestions(),
                ScoreCalculator.average(stats.getTotalScore(), stats.getTotalSessions()),
                stats.getLastPracticedAt()
        );
    }
}