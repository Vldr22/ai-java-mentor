package com.aijavamentor.strategy;

import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SelfEvaluation;

/**
 * Процессор обработки ответа пользователя.
 * Отвечает за логику получения оценки и сохранения ответа
 * в зависимости от режима обучения.
 */
public interface AnswerProcessor {

    LearningMode getMode();

    Answer process(String sessionId, String questionId,
                   String userAnswer, SelfEvaluation selfEvaluation);

}
