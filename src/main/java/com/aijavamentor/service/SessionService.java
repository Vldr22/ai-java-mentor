package com.aijavamentor.service;

import com.aijavamentor.constants.SessionKeys;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис для управления сессиями обучения.
 * Отвечает за создание, получение и завершение сессий.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;
    private final MongoTemplate mongoTemplate;

    /**
     * Создаёт новую сессию обучения по теме.
     *
     * @param topicName     название темы
     * @param mode          режим обучения
     * @param sessionLength длина сессии
     * @return созданная сессия
     */
    public Session startSession(TopicName topicName, LearningMode mode, SessionLength sessionLength) {
        log.debug("Starting session for topic: {}, mode: {}, length: {}", topicName, mode, sessionLength);
        Session session = buildSession(topicName, mode, sessionLength);
        return sessionRepository.save(session);
    }

    public Session getSession(String sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> ResourceNotFoundException.sessionById(sessionId));
    }

    /**
     * Сохраняет список вопросов сессии после её создания.
     *
     * @param sessionId   идентификатор сессии
     * @param questionIds список ID вопросов для сессии
     */
    public void setQuestionIds(String sessionId, List<String> questionIds) {
        Session session = getSession(sessionId);
        session.setQuestionIds(questionIds);
        sessionRepository.save(session);
        log.debug("Set {} question ids for session: {}", questionIds.size(), sessionId);
    }

    /**
     * Завершает сессию. Средний балл считается через калькулятор в фасаде.
     *
     * @param sessionId    идентификатор сессии
     * @param averageScore средний балл рассчитанный калькулятором
     * @return завершённая сессия
     */
    public Session finishSession(String sessionId, double averageScore) {
        log.debug("Finishing session: {}", sessionId);
        Session session = getSession(sessionId);
        session.setFinishedAt(LocalDateTime.now());
        double rounded = Math.round(averageScore * 100.0) / 100.0;
        session.setAverageScore(rounded);
        return sessionRepository.save(session);
    }

    /**
     * Атомарно инкрементирует счётчик отвеченных вопросов в сессии
     * и возвращает обновлённую сессию — без повторного чтения.
     *
     * @param sessionId идентификатор сессии
     * @return сессия с уже инкрементированным счётчиком
     */
    public Session incrementTotalQuestions(String sessionId) {
        Session updated = mongoTemplate.findAndModify(
                Query.query(Criteria.where(SessionKeys.ID).is(sessionId)),
                new Update().inc(SessionKeys.TOTAL_QUESTIONS, 1),
                FindAndModifyOptions.options().returnNew(true),
                Session.class
        );
        log.debug("Incremented totalQuestions for session: {}", sessionId);
        return updated;
    }

    /**
     * Проверяет достигнут ли лимит вопросов в сессии.
     *
     * @param session сессия обучения
     * @return true если количество отвеченных вопросов достигло лимита
     */
    public boolean isSessionCompleted(Session session) {
        return session.getTotalQuestions() >= session.getSessionLength().getMaxQuestions(session.getMode().getContentType());
    }

    private Session buildSession(TopicName topicName, LearningMode mode, SessionLength sessionLength) {
        return Session.builder()
                .topicName(topicName)
                .mode(mode)
                .startedAt(LocalDateTime.now())
                .sessionLength(sessionLength)
                .build();
    }
}