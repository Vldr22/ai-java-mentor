package com.aijavamentor.strategy;

import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SelfEvaluation;
import com.aijavamentor.service.AnswerService;
import com.aijavamentor.service.QuestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Процессор ответов для режима QUIZ.
 * Делегирует оценку ответа AI клиенту.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class QuizAnswerProcessor implements AnswerProcessor {

    private final AnswerService answerService;
    private final QuestionService questionService;

    @Override
    public LearningMode getMode() {
        return LearningMode.QUIZ;
    }

    /**
     * Получает вопрос по ID, отправляет ответ на оценку AI и сохраняет результат.
     */
    @Override
    public Answer process(String sessionId, String questionId,
                          String userAnswer, SelfEvaluation selfEvaluation) {
        log.debug("Processing QUIZ answer for session: {}, question: {}", sessionId, questionId);
        String questionContent = questionService.getQuestionById(questionId).getContent();
        return answerService.saveQuizAnswer(sessionId, questionId, userAnswer, questionContent);
    }

}
