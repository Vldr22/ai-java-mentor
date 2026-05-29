package com.aijavamentor.service;

import com.aijavamentor.ai_client.AiResponseParser;
import com.aijavamentor.constants.SuccessMessages;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.dto.response.AiFeedbackResponse;
import com.aijavamentor.dto.response.AnswerResponse;
import com.aijavamentor.dto.response.QuestionResponse;
import com.aijavamentor.dto.response.SessionResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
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

    private final ObjectMapper objectMapper;

    /**
     * Маппинг Session → SessionResponse.
     */
    public SessionResponse toSessionResponse(Session session, String message) {
        return new SessionResponse(
                session.getId(),
                session.getTopicName(),
                session.getMode(),
                session.getTotalQuestions(),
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
     * Парсит JSON фидбек от AI в объект.
     */
    public AnswerResponse toAnswerResponse(Answer answer) {
        AiFeedbackResponse feedback = null;
        if (answer.getAiFeedback() != null) {
            try {
                String cleaned = AiResponseParser.cleanMarkdown(answer.getAiFeedback());
                feedback = objectMapper.readValue(cleaned, AiFeedbackResponse.class);
            } catch (Exception e) {
                log.warn("Failed to parse aiFeedback: {}", answer.getAiFeedback());
            }
        }
        return new AnswerResponse(
                answer.getId(),
                answer.getScore(),
                feedback,
                answer.getSelfEvaluation(),
                SuccessMessages.ANSWER_SAVED
        );
    }
}
