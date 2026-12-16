package com.aijavamentor.strategy;

import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SelfEvaluation;
import com.aijavamentor.dto.request.FlashcardAnswerRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Стратегия режима FLASHCARD. Балл выставляет сам пользователь самооценкой
 * (KNOWN=10, UNKNOWN=0), AI не вызывается. Стриминг не поддерживается.
 */
@Slf4j
@Component
public class FlashcardStrategy implements LearningModeStrategy<FlashcardAnswerRequest> {

    @Override
    public LearningMode mode() {
        return LearningMode.FLASHCARD;
    }

    @Override
    public Answer process(FlashcardAnswerRequest request, Question question, Session session) {
        log.debug("Processing FLASHCARD answer for session: {}, question: {}",
                session.getId(), request.questionId());
        return Answer.builder()
                .ownerId(session.getOwnerId())
                .sessionId(session.getId())
                .mode(mode())
                .questionId(request.questionId())
                .selfEvaluation(request.selfEvaluation())
                .answeredAt(LocalDateTime.now())
                .build();
    }

    @Override
    public int answerScore(Answer answer) {
        return answer.getSelfEvaluation() == SelfEvaluation.KNOWN ? 10 : 0;
    }
}
