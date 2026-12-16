package com.aijavamentor.service;

import com.aijavamentor.constants.SessionKeys;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.SessionStatus;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.internal.TopicStatsUpdate;
import com.aijavamentor.exception.InvalidSessionStateException;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.properties.SessionLengthProperties;
import com.aijavamentor.repository.SessionRepository;
import com.aijavamentor.utils.ScoreCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Управляет жизненным циклом сессии и проверяет условия переходов при записи в MongoDB.
 */
@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;
    private final TopicStatsService topicStatsService;
    private final MongoTemplate mongoTemplate;
    private final SessionLengthProperties sessionLengthProperties;

    /**
     * Возвращает сессию только её владельцу.
     */
    public Session getSession(String sessionId, String ownerId) {
        return sessionRepository.findByIdAndOwnerId(sessionId, ownerId)
                .orElseThrow(() -> ResourceNotFoundException.sessionById(sessionId));
    }

    /**
     * Создаёт сессию до подбора вопросов.
     */
    public Session startSession(TopicName topicName, LearningMode mode, SessionLength sessionLength, String ownerId) {
        return sessionRepository.save(buildSession(topicName, mode, sessionLength, ownerId));
    }

    /**
     * Атомарно закрепляет вопросы за сессией. При параллельной активации
     * возвращает сессию с первым сохранённым набором вопросов.
     */
    public Session activateSession(String sessionId, String ownerId, List<String> questionIds) {
        Criteria created = sessionInStatus(sessionId, ownerId, SessionStatus.CREATED);
        Update update = new Update()
                .set(SessionKeys.QUESTION_IDS, questionIds)
                .set(SessionKeys.STATUS, SessionStatus.ACTIVE);

        Session activated = updateIfMatched(created, update);

        if (activated != null) {
            return activated;
        }

        Session current = getSession(sessionId, ownerId);
        if (current.getQuestionIds() == null) {
            throw InvalidSessionStateException.notPrepared(sessionId);
        }

        return current;
    }

    /**
     * Атомарно резервирует текущий вопрос. Возвращает сессию с идентификатором
     * попытки для последующего завершения или отмены обработки.
     */
    public Session beginAnswer(Session session, String questionId) {
        if (questionId == null || questionId.isBlank()) {
            throw InvalidSessionStateException.answerConflict(session.getId());
        }

        String currentQuestion = SessionKeys.QUESTION_ID_AT_INDEX.formatted(session.getTotalQuestions());
        Criteria criteria = activeSessionAtProgress(session).and(currentQuestion).is(questionId);
        Update update = new Update()
                .set(SessionKeys.STATUS, SessionStatus.PROCESSING)
                .set(SessionKeys.PROCESSING_ID, UUID.randomUUID().toString())
                .set(SessionKeys.PROCESSING_STARTED_AT, LocalDateTime.now());

        return applyAnswerTransition(session.getId(), criteria, update);
    }

    /**
     * Засчитывает ответ и освобождает сессию только для текущей попытки.
     */
    public Session completeAnswer(Session session) {
        Update update = releaseProcessing().inc(SessionKeys.TOTAL_QUESTIONS, 1);
        return applyAnswerTransition(session.getId(), currentAttempt(session), update);
    }

    /**
     * Отменяет текущую попытку без изменения прогресса.
     */
    public void cancelAnswer(Session session) {
        applyAnswerTransition(session.getId(), currentAttempt(session), releaseProcessing());
    }

    /**
     * Фиксирует результат и статистику темы в одной транзакции.
     * Повторное завершение возвращает сохранённую сессию без нового начисления.
     */
    @Transactional
    public Session finishSession(Session session, double averageScore) {
        Update update = new Update()
                .set(SessionKeys.STATUS, SessionStatus.FINISHED)
                .set(SessionKeys.FINISHED_AT, LocalDateTime.now())
                .set(SessionKeys.AVERAGE_SCORE, ScoreCalculator.round(averageScore));
        Session finished = updateIfMatched(activeSessionAtProgress(session), update);
        if (finished == null) {
            return getFinishedSession(session);
        }

        if (finished.getMode() != LearningMode.FLASHCARD) {
            topicStatsService.updateStats(new TopicStatsUpdate(finished.getOwnerId(), finished.getTopicName(),
                    finished.getMode().getContentType(), finished.getTotalQuestions(), averageScore));
        }
        return finished;
    }

    /**
     * Проверяет, исчерпан ли лимит вопросов, включая период до явного завершения сессии.
     */
    public boolean isSessionCompleted(Session session) {
        int maxQuestions = sessionLengthProperties.maxQuestions(
                session.getSessionLength(), session.getMode().getContentType());
        return session.getTotalQuestions() >= maxQuestions;
    }

    private Session getFinishedSession(Session session) {
        Session current = getSession(session.getId(), session.getOwnerId());
        if (current.getStatus() != SessionStatus.FINISHED) {
            throw InvalidSessionStateException.finishConflict(session.getId());
        }
        return current;
    }

    private Criteria sessionInStatus(String sessionId, String ownerId, SessionStatus status) {
        return Criteria.where(SessionKeys.ID).is(sessionId)
                .and(SessionKeys.OWNER_ID).is(ownerId)
                .and(SessionKeys.STATUS).is(status);
    }

    private Criteria activeSessionAtProgress(Session session) {
        return sessionInStatus(session.getId(), session.getOwnerId(), SessionStatus.ACTIVE)
                .and(SessionKeys.TOTAL_QUESTIONS).is(session.getTotalQuestions());
    }

    private Criteria currentAttempt(Session session) {
        String processingId = session.getProcessingId();
        if (processingId == null || processingId.isBlank()) {
            throw InvalidSessionStateException.answerConflict(session.getId());
        }

        return sessionInStatus(session.getId(), session.getOwnerId(), SessionStatus.PROCESSING)
                .and(SessionKeys.PROCESSING_ID).is(processingId);
    }

    private Update releaseProcessing() {
        return new Update()
                .set(SessionKeys.STATUS, SessionStatus.ACTIVE)
                .unset(SessionKeys.PROCESSING_ID)
                .unset(SessionKeys.PROCESSING_STARTED_AT);
    }

    private Session applyAnswerTransition(String sessionId, Criteria criteria, Update update) {
        Session updated = updateIfMatched(criteria, update);
        if (updated == null) {
            throw InvalidSessionStateException.answerConflict(sessionId);
        }
        return updated;
    }

    private Session updateIfMatched(Criteria criteria, Update update) {
        return mongoTemplate.findAndModify(Query.query(criteria), update,
                FindAndModifyOptions.options().returnNew(true), Session.class);
    }

    private Session buildSession(TopicName topicName, LearningMode mode, SessionLength sessionLength, String ownerId) {
        return Session.builder()
                .ownerId(ownerId)
                .topicName(topicName)
                .mode(mode)
                .startedAt(LocalDateTime.now())
                .sessionLength(sessionLength)
                .status(SessionStatus.CREATED)
                .build();
    }
}
