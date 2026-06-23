package com.aijavamentor.strategy;

import com.aijavamentor.client.AiResponseParser;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.dto.request.CodeReviewAnswerRequest;
import com.aijavamentor.service.AnswerService;
import org.springframework.stereotype.Component;

/**
 * Стратегия режима CODE_REVIEW. Пользователь текстом ревьюит «плохой» Java-код
 * (что не так, почему, как починить), AI оценивает ревью стримингом,
 * балл берётся из фидбека AI.
 */
@Component
public class CodeReviewStrategy extends AbstractAiFeedbackStrategy<CodeReviewAnswerRequest> {

    public CodeReviewStrategy(AiResponseParser aiResponseParser, AnswerService answerService) {
        super(aiResponseParser, answerService);
    }

    @Override
    public LearningMode mode() {
        return LearningMode.CODE_REVIEW;
    }

    @Override
    protected String userText(CodeReviewAnswerRequest request) {
        return request.userAnswer();
    }
}