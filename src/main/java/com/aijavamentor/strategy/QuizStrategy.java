package com.aijavamentor.strategy;

import com.aijavamentor.ai_client.AiClient;
import com.aijavamentor.ai_client.AiResponseParser;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.dto.request.QuizAnswerRequest;
import com.aijavamentor.service.AnswerService;
import org.springframework.stereotype.Component;

/**
 * Стратегия режима QUIZ. Пользователь отвечает текстом, AI оценивает ответ
 * (синхронно или стримингом), балл берётся из фидбека AI.
 */
@Component
public class QuizStrategy extends AbstractAiFeedbackStrategy<QuizAnswerRequest> {

    public QuizStrategy(AiClient aiClient, AiResponseParser aiResponseParser, AnswerService answerService) {
        super(aiClient, aiResponseParser, answerService);
    }

    @Override
    public LearningMode mode() {
        return LearningMode.QUIZ;
    }

    @Override
    protected String userText(QuizAnswerRequest request) {
        return request.userAnswer();
    }
}
