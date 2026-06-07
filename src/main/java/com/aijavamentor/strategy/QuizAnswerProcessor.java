package com.aijavamentor.strategy;

import com.aijavamentor.ai_client.AiClient;
import com.aijavamentor.ai_client.AiResponseParser;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SelfEvaluation;
import com.aijavamentor.dto.response.AiFeedbackResponse;
import com.aijavamentor.service.AnswerService;
import com.aijavamentor.service.QuestionService;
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
    private final QuestionService questionService;
    private final AiClient aiClient;

    @Override
    public LearningMode getMode() {
        return LearningMode.QUIZ;
    }

    /**
     * Получает вопрос по ID, отправляет ответ на оценку AI,
     * парсит фидбек и сохраняет результат.
     */
    @Override
    public Answer process(String sessionId, String questionId,
                          String userAnswer, SelfEvaluation selfEvaluation) {
        log.debug("Processing QUIZ answer for session: {}, question: {}", sessionId, questionId);
        String questionContent = questionService.getQuestionById(questionId).getContent();
        String aiResponse = aiClient.evaluateAnswerSync(questionContent, userAnswer);
        return saveWithAIFeedback(sessionId, questionId, userAnswer, aiResponse);
    }

    /**
     * Парсит накопленный текст стримингового ответа AI и сохраняет результат.
     *
     * @param sessionId  идентификатор сессии
     * @param questionId идентификатор вопроса
     * @param userAnswer текст ответа пользователя
     * @param fullText   полный накопленный текст от AI
     */
    public void processStream(String sessionId, String questionId,
                                String userAnswer, String fullText) {
        log.debug("Processing streamed QUIZ answer for session: {}, question: {}", sessionId, questionId);
        saveWithAIFeedback(sessionId, questionId, userAnswer, fullText);
    }

    private Answer saveWithAIFeedback(String sessionId, String questionId,
                                      String userAnswer, String aiResponse) {
        AiFeedbackResponse feedback = AiResponseParser.parseFeedback(aiResponse);
        Answer answer = answerService.saveQuizAnswer(sessionId, questionId, userAnswer, feedback);
        questionService.updateBestScore(questionId, answer.getScore(), userAnswer);
        return answer;
    }
}