package com.aijavamentor.strategy;

import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SelfEvaluation;
import com.aijavamentor.service.AnswerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Процессор ответов для режима FLASHCARD.
 * Сохраняет самооценку пользователя без обращения к AI.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FlashcardAnswerProcessor implements AnswerProcessor {

    private final AnswerService answerService;

    @Override
    public LearningMode getMode() {
        return LearningMode.FLASHCARD;
    }

    /**
     * Сохраняет самооценку пользователя — знал или не знал.
     */
    @Override
    public Answer process(String sessionId, String questionId, String userAnswer, SelfEvaluation selfEvaluation) {
        log.debug("Processing FLASHCARD answer for session: {}, question: {}", sessionId, questionId);
        return answerService.saveFlashcardAnswer(sessionId, questionId, selfEvaluation);
    }
}
