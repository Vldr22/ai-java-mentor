package com.aijavamentor.strategy;

import com.aijavamentor.ai_client.AiClient;
import com.aijavamentor.ai_client.AiEvaluationRequest;
import com.aijavamentor.ai_client.AiResponseParser;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.dto.internal.AnswerContext;
import com.aijavamentor.dto.response.AiFeedbackResponse;
import com.aijavamentor.service.AnswerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Процессор ответов для режима QUIZ.
 * Получает оценку от AI, парсит фидбек и сохраняет ответ.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class QuizAnswerProcessor implements AnswerProcessor {

    private final AnswerService answerService;
    private final AiClient aiClient;
    private final AiResponseParser aiResponseParser;

    @Override
    public LearningMode getMode() {
        return LearningMode.QUIZ;
    }

    /**
     * Получает вопрос по ID, отправляет ответ на оценку AI,
     * парсит фидбек и сохраняет результат.
     */
    @Override
    public Answer process(AnswerContext context) {
        log.debug("Processing QUIZ answer for session: {}, question: {}",
                context.sessionId(), context.questionId());
        String aiResponse = aiClient.evaluateAnswerSync(
                new AiEvaluationRequest(context.questionContent(), context.userAnswer(), LearningMode.QUIZ));
        return saveWithAIFeedback(context, aiResponse);
    }

    /**
     * Парсит накопленный текст стримингового ответа AI и сохраняет результат.
     *
     * @param context  контекст сессии
     * @param fullText полный накопленный текст от AI
     */
    public Answer processStream(AnswerContext context, String fullText) {
        log.debug("Processing streamed QUIZ answer for session: {}, question: {}",
                context.sessionId(), context.questionId());
        return saveWithAIFeedback(context, fullText);
    }

    private Answer saveWithAIFeedback(AnswerContext context, String aiResponse) {
        AiFeedbackResponse feedback = aiResponseParser.parseFeedback(aiResponse);
        return answerService.saveQuizAnswer(
                context.sessionId(), context.questionId(), context.userAnswer(), feedback);
    }
}