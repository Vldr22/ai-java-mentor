package com.aijavamentor.strategy;

import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.dto.internal.AnswerContext;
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

    @Override
    public Answer process(AnswerContext context) {
        log.debug("Processing FLASHCARD answer for session: {}, question: {}",
                context.sessionId(), context.questionId());
        return answerService.saveFlashcardAnswer(
                context.sessionId(), context.questionId(), context.selfEvaluation());
    }
}
