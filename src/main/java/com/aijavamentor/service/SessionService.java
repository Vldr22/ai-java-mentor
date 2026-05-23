package com.aijavamentor.service;

import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Сервис для управления сессиями обучения.
 * Отвечает за создание, получение и завершение сессий.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;

    /**
     * Создаёт новую сессию обучения по теме.
     *
     * @param topicName название темы
     * @param mode      режим обучения
     * @return созданная сессия
     */
    public Session startSession(TopicName topicName, LearningMode mode) {
        log.debug("Starting session for topic: {}, mode: {}", topicName, mode);
        Session session = buildSession(topicName, mode);
        return sessionRepository.save(session);
    }

    /**
     * Завершает сессию. Средний балл считается через калькулятор в фасаде.
     *
     * @param sessionId    идентификатор сессии
     * @param averageScore средний балл рассчитанный калькулятором
     * @return завершённая сессия
     */
    @Transactional
    public Session finishSession(String sessionId, double averageScore) {
        log.debug("Finishing session: {}", sessionId);
        Session session = getSession(sessionId);
        session.setFinishedAt(LocalDateTime.now());
        session.setAverageScore(averageScore);
        return sessionRepository.save(session);
    }

    /**
     * Возвращает сессию по идентификатору.
     *
     * @param sessionId идентификатор сессии
     * @return сессия
     */
    public Session getSession(String sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> ResourceNotFoundException.sessionById(sessionId));
    }

    /**
     * Создаёт объект сессии с начальными значениями.
     *
     * @param topicName название темы
     * @param mode      режим обучения
     * @return объект сессии
     */
    private Session buildSession(TopicName topicName, LearningMode mode) {
        return Session.builder()
                .topicName(topicName.name())
                .mode(mode)
                .startedAt(LocalDateTime.now())
                .build();
    }
}