package com.aijavamentor.strategy;

import com.aijavamentor.ai_client.AiFeedbackRequest;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.dto.request.SubmitAnswerRequest;

/**
 * Дополнительная способность режима — стриминговый фидбек по ответу через AI.
 * Реализуют режимы с AI-оценкой ответа (через {@link AbstractAiFeedbackStrategy}).
 * {@code LearningFacade} выбирает эту способность через {@code instanceof}.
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
