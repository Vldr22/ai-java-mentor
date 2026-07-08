package com.aijavamentor.service;

import com.aijavamentor.constants.SessionKeys;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.properties.SessionLengthProperties;
import com.aijavamentor.repository.SessionRepository;
import com.aijavamentor.utils.ScoreCalculator;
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
    private final SessionLengthProperties sessionLengthProperties;

    public Session getSession(String sessionId, String ownerId) {
        return sessionRepository.findByIdAndOwnerId(sessionId, ownerId)
                .orElseThrow(() -> ResourceNotFoundException.sessionById(sessionId));
    }

    public Session startSession(TopicName topicName, LearningMode mode, SessionLength sessionLength, String ownerId) {
        return sessionRepository.save(buildSession(topicName, mode, sessionLength, ownerId));
    }

    /**
     * Записывает выбранные вопросы в сессию точечным апдейтом.
     */
    public void setQuestionIds(String sessionId, List<String> questionIds) {
        mongoTemplate.updateFirst(queryById(sessionId),
                new Update().set(SessionKeys.QUESTION_IDS, questionIds),
                Session.class);
        log.debug("Set {} question ids for session: {}", questionIds.size(), sessionId);
    }

    /**
     * Завершает сессию: проставляет время окончания и итоговый средний балл,
     * возвращает обновлённую сессию одним атомарным апдейтом.
     */
    public Session finishSession(String sessionId, double averageScore) {
        return mongoTemplate.findAndModify(queryById(sessionId),
                new Update()
                        .set(SessionKeys.FINISHED_AT, LocalDateTime.now())
                        .set(SessionKeys.AVERAGE_SCORE, ScoreCalculator.round(averageScore)),
                FindAndModifyOptions.options().returnNew(true),
                Session.class);
    }

    /**
     * Атомарно инкрементирует счётчик отвеченных вопросов и возвращает
     * обновлённую сессию — без повторного чтения.
     */
    public Session incrementTotalQuestions(String sessionId) {
        return mongoTemplate.findAndModify(queryById(sessionId),
                new Update().inc(SessionKeys.TOTAL_QUESTIONS, 1),
                FindAndModifyOptions.options().returnNew(true),
                Session.class);
    }

    public boolean isSessionCompleted(Session session) {
        int maxQuestions = sessionLengthProperties.maxQuestions(
                session.getSessionLength(), session.getMode().getContentType());
        return session.getTotalQuestions() >= maxQuestions;
    }

    private Query queryById(String sessionId) {
        return Query.query(Criteria.where(SessionKeys.ID).is(sessionId));
    }

    private Session buildSession(TopicName topicName, LearningMode mode, SessionLength sessionLength, String ownerId) {
        return Session.builder()
                .ownerId(ownerId)
                .topicName(topicName)
                .mode(mode)
                .startedAt(LocalDateTime.now())
                .sessionLength(sessionLength)
                .build();
    }
}