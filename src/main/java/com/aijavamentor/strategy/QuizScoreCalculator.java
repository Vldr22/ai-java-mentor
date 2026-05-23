package com.aijavamentor.strategy;

import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.enums.LearningMode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Стратегия для режима QUIZ.
 * Балл выставляет AI, считается среднее по всем ответам.
 */
@Slf4j
@Component
public class QuizScoreCalculator implements ScoreCalculator {

    @Override
    public LearningMode getMode() {
        return LearningMode.QUIZ;
    }

    @Override
    public int getAnswerScore(Answer answer) {
        return answer.getScore() != null ? answer.getScore() : 0;
    }

    @Override
    public double calculateAverageScore(List<Answer> answers) {
        return answers.stream()
                .mapToInt(this::getAnswerScore)
                .average()
                .orElse(0.0);
    }

}
