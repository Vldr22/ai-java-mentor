package com.aijavamentor.strategy;

import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.enums.LearningMode;

import java.util.List;

/**
 * Стратегия обучения — определяет логику подсчёта результата
 * и обработки ответа в зависимости от режима.
 */
public interface ScoreCalculator {

    LearningMode getMode();

    /**
     * Возвращает балл за ответ.
     * В QUIZ режиме — балл от AI (0-10).
     * В FLASHCARD режиме — 10 если KNOWN, 0 если UNKNOWN.
     *
     * @param answer ответ пользователя
     * @return балл от 0 до 10
     */
    int getAnswerScore(Answer answer);

    /**
     * Считает средний балл по списку ответов сессии.
     *
     * @param answers список ответов
     * @return средний балл от 0 до 10
     */
    double calculateAverageScore(List<Answer> answers);

}
