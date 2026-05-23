package com.aijavamentor.strategy;

import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SelfEvaluation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Стратегия для режима FLASHCARD.
 * Балл выставляет сам пользователь — KNOWN=10, UNKNOWN=0.
 */
@Slf4j
@Component
public class FlashcardScoreCalculator implements ScoreCalculator {

    @Override
    public LearningMode getMode() {
        return LearningMode.FLASHCARD;
    }

    @Override
    public int getAnswerScore(Answer answer) {
        return answer.getSelfEvaluation() == SelfEvaluation.KNOWN ? 10 : 0;
    }

    @Override
    public double calculateAverageScore(List<Answer> answers) {
        return answers.stream()
                .mapToInt(this::getAnswerScore)
                .average()
                .orElse(0.0);
    }

}


