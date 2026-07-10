package com.aijavamentor.service;

import com.aijavamentor.constants.OwnerConstants;
import com.aijavamentor.constants.SuccessMessages;
import com.aijavamentor.domain.AccessKey;
import com.aijavamentor.domain.AiFeedback;
import com.aijavamentor.domain.AiUsageDaily;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.TopicStats;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.dto.internal.CreatedAccessKey;
import com.aijavamentor.dto.internal.QuestionPoolStatus;
import com.aijavamentor.dto.response.AccessKeyResponse;
import com.aijavamentor.dto.response.AiFeedbackResponse;
import com.aijavamentor.dto.response.AiUsageResponse;
import com.aijavamentor.dto.response.AnswerResponse;
import com.aijavamentor.dto.response.AnsweredQuestionSummary;
import com.aijavamentor.dto.response.CreatedAccessKeyResponse;
import com.aijavamentor.dto.response.OwnerResponse;
import com.aijavamentor.dto.response.QuestionPoolResponse;
import com.aijavamentor.dto.response.QuestionPoolStatusResponse;
import com.aijavamentor.dto.response.QuestionResponse;
import com.aijavamentor.dto.response.SessionResponse;
import com.aijavamentor.dto.response.SessionResultResponse;
import com.aijavamentor.dto.response.TopicStatsResponse;
import com.aijavamentor.utils.ScoreCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Маппинг доменных объектов в DTO — вся конвертация в одном месте.
 */
@Service
@RequiredArgsConstructor
public class MappingService {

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
     * Балл уже нормализован стратегией режима ({@code answerScore}) — единая шкала 0-10.
     */
    public AnsweredQuestionSummary toAnsweredQuestionSummary(Question question, int score) {
        return new AnsweredQuestionSummary(
                question.getId(),
                question.getContent(),
                score
        );
    }

    /**
     * В FLASHCARD эталоном служит лучший ответ из пула ({@code bestAnswer}) — реальный ответ,
     * оценённый AI ≥ exemplaryMinScore. Пока пул его не накопил, эталон null — фронт показывает заглушку.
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
     * Средний балл считается на лету из totalScore/totalSessions — не хранится в БД.
     */
    public TopicStatsResponse toTopicStatsResponse(TopicStats stats) {
        return new TopicStatsResponse(
                stats.getTopicName().name(),
                stats.getContentType(),
                stats.getTotalSessions(),
                stats.getTotalQuestions(),
                ScoreCalculator.average(stats.getTotalScore(), stats.getTotalSessions()),
                stats.getLastPracticedAt()
        );
    }

    /**
     * Сырой ключ показывается один раз при создании — в списке его уже нет.
     */
    public CreatedAccessKeyResponse toCreatedAccessKeyResponse(CreatedAccessKey created) {
        return new CreatedAccessKeyResponse(
                created.accessKey().getId(),
                created.rawKey(),
                created.accessKey().getDescription()
        );
    }

    public AccessKeyResponse toAccessKeyResponse(AccessKey accessKey) {
        return new AccessKeyResponse(
                accessKey.getId(),
                accessKey.getDescription(),
                accessKey.getStatus(),
                accessKey.getCreatedAt()
        );
    }

    public QuestionPoolResponse toQuestionPoolResponse(Question question) {
        return new QuestionPoolResponse(
                question.getId(),
                question.getContent(),
                question.getUsedCount(),
                question.getBestScore(),
                question.getCreatedAt()
        );
    }

    public AiUsageResponse toAiUsageResponse(AiUsageDaily usage) {
        return new AiUsageResponse(
                usage.getId(),
                usage.getInputTokens(),
                usage.getOutputTokens(),
                usage.getCacheCreationTokens(),
                usage.getCacheReadTokens(),
                usage.getCostCents(),
                usage.getRequestCount()
        );
    }

    /**
     * Роль владельца выводится из его id.
     */
    public OwnerResponse toOwnerResponse(String ownerId) {
        return new OwnerResponse(ownerId, OwnerConstants.roleOf(ownerId));
    }

    public QuestionPoolStatusResponse toQuestionPoolStatusResponse(QuestionPoolStatus status) {
        return new QuestionPoolStatusResponse(
                status.topicName(),
                status.contentType(),
                status.count(),
                status.limit()
        );
    }

    /**
     * Null для FLASHCARD-ответов — там AI-фидбек не заполняется.
     */
    private AiFeedbackResponse toAiFeedbackResponse(AiFeedback feedback) {
        if (feedback == null) {
            return null;
        }

        List<AiFeedbackResponse.ExplanationBlock> explanation =
                feedback.explanation().stream()
                .map(block -> new AiFeedbackResponse.ExplanationBlock(
                        block.type(),
                        block.content(),
                        block.language()))
                .toList();

        return new AiFeedbackResponse(feedback.score(), feedback.feedback(), explanation);
    }
}