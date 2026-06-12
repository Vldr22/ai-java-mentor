package com.aijavamentor.strategy;

import com.aijavamentor.ai_client.AiFeedbackRequest;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.dto.request.SubmitAnswerRequest;

/**
 * Дополнительная способность режима — стриминговый фидбек по ответу через AI.
 * Реализуют только режимы, где ответ оценивает AI (сейчас QUIZ). Диспетч в
 * {@code LearningFacade} проверяет наличие этой способности через {@code instanceof}.
 *
 * @param <T> тип запроса ответа для этого режима
 */
public interface StreamingStrategy<T extends SubmitAnswerRequest> {

    /**
     * Формирует запрос на стриминговый фидбек от AI.
     */
    AiFeedbackRequest toFeedbackRequest(T request, Question question);

    /**
     * Сохраняет результат по накопленному тексту стримингового ответа AI.
     */
    Answer processStreamed(T request, Question question, Session session, String accumulatedText);
}
