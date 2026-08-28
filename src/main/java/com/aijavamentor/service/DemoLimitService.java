package com.aijavamentor.service;

import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.exception.DemoLimitExceededException;
import com.aijavamentor.exception.InvalidLearningRequestException;
import com.aijavamentor.properties.DemoLimitProperties;
import com.aijavamentor.repository.AnswerRepository;
import com.aijavamentor.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Проверка лимитов роли DEMO: количество сессий и отвеченных вопросов на владельца.
 */
@Service
@RequiredArgsConstructor
public class DemoLimitService {

    public static final SessionLength ALLOWED_SESSION_LENGTH = SessionLength.SHORT;

    private final DemoLimitProperties demoLimitProperties;
    private final SessionRepository sessionRepository;
    private final AnswerRepository answerRepository;

    /**
     * Ограничивает число созданных сессий владельца по режиму - независимый гард
     * от накопительного лимита вопросов, действует на все режимы, включая FLASHCARD.
     */
    public void enforceSessionLimit(String ownerId, LearningMode mode) {
        long sessions = sessionRepository.countByOwnerIdAndMode(ownerId, mode);
        if (sessions >= demoLimitProperties.maxSessionsPerMode()) {
            throw DemoLimitExceededException.sessionLimit(mode);
        }
    }

    /**
     * Ограничивает длину сессии ролью DEMO - доступна только SHORT.
     */
    public void enforceLengthLimit(SessionLength sessionLength) {
        if (sessionLength != ALLOWED_SESSION_LENGTH) {
            throw InvalidLearningRequestException.demoSessionLengthNotAllowed(sessionLength);
        }
    }

    /**
     * Ограничивает число отвеченных вопросов владельца по режиму - реальная AI-стоимость
     * (фидбек тратится на ответ, не на просмотр вопроса). Режимы без AI-оценки в
     * конфигурации отсутствуют - для них лимита по вопросам нет.
     */
    public void enforceAnswerLimit(String ownerId, LearningMode mode) {
        Integer maxQuestions = demoLimitProperties.maxQuestions().get(mode);

        if (maxQuestions == null) {
            return;
        }

        long answered = answerRepository.countByOwnerIdAndMode(ownerId, mode);

        if (answered >= maxQuestions) {
            throw DemoLimitExceededException.questionLimit(mode);
        }
    }
}