package com.aijavamentor.service;

import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.enums.SelfEvaluation;
import com.aijavamentor.dto.response.AiFeedbackResponse;
import com.aijavamentor.repository.AnswerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис для управления ответами пользователя.
 * Отвечает только за сохранение ответов в базу данных.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnswerService {

    private final AnswerRepository answerRepository;

    /**
     * Сохраняет ответ пользователя в режиме QUIZ с готовым AI фидбеком.
     *
     * @param sessionId  идентификатор сессии
     * @param questionId идентификатор вопроса
     * @param userAnswer текст ответа пользователя
     * @param feedback   распарсенный AI фидбек
     * @return сохранённый ответ
     */
    public Answer saveQuizAnswer(String sessionId, String questionId,
                                 String userAnswer, AiFeedbackResponse feedback) {
        log.debug("Saving quiz answer for session: {}, question: {}", sessionId, questionId);
        return answerRepository.save(buildQuizAnswer(sessionId, questionId, userAnswer, feedback));
    }

    /**
     * Сохраняет самооценку пользователя в режиме FLASHCARD.
     *
     * @param sessionId      идентификатор сессии
     * @param questionId     идентификатор вопроса
     * @param selfEvaluation оценка пользователя
     * @return сохранённый ответ
     */
    public Answer saveFlashcardAnswer(String sessionId, String questionId,
                                      SelfEvaluation selfEvaluation) {
        log.debug("Saving flashcard answer for session: {}, question: {}", sessionId, questionId);
        return answerRepository.save(buildFlashcardAnswer(sessionId, questionId, selfEvaluation));
    }

    /**
     * Возвращает все ответы по сессии.
     *
     * @param sessionId идентификатор сессии
     * @return список ответов
     */
    public List<Answer> getAnswersBySessionId(String sessionId) {
        return answerRepository.findBySessionId(sessionId);
    }

    private Answer buildQuizAnswer(String sessionId, String questionId,
                                   String userAnswer, AiFeedbackResponse feedback) {
        return Answer.builder()
                .sessionId(sessionId)
                .questionId(questionId)
                .userAnswer(userAnswer)
                .aiFeedback(feedback)
                .score(feedback != null ? feedback.score() : 0)
                .answeredAt(LocalDateTime.now())
                .build();
    }

    private Answer buildFlashcardAnswer(String sessionId, String questionId,
                                        SelfEvaluation selfEvaluation) {
        return Answer.builder()
                .sessionId(sessionId)
                .questionId(questionId)
                .selfEvaluation(selfEvaluation)
                .answeredAt(LocalDateTime.now())
                .build();
    }
}