package com.aijavamentor.service;

import com.aijavamentor.constants.TopicStatsKeys;
import com.aijavamentor.domain.TopicStats;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.repository.TopicStatsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Сервис для управления статистикой по темам.
 * Обновляется при завершении каждой сессии.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TopicStatsService {

    private final TopicStatsRepository topicStatsRepository;
    private final MongoTemplate mongoTemplate;

    public List<TopicStats> getAllStats(String ownerId, ContentType contentType) {
        return topicStatsRepository.findAllByOwnerIdAndContentType(ownerId, contentType);
    }

    public Optional<TopicStats> getStats(String ownerId, TopicName topicName, ContentType contentType) {
        return topicStatsRepository.findByOwnerIdAndTopicNameAndContentType(ownerId, topicName, contentType);
    }

    public void deleteStats(String ownerId, ContentType contentType) {
        topicStatsRepository.deleteByOwnerIdAndContentType(ownerId, contentType);
        log.debug("Deleted topic stats for owner: {}, contentType: {}", ownerId, contentType);
    }

    /**
     * Все id владельцев, у которых есть хотя бы одна запись статистики (USER, DEMO и ADMIN).
     */
    public List<String> findDistinctOwnerIds() {
        return mongoTemplate.findDistinct(new Query(), TopicStatsKeys.OWNER_ID, TopicStats.class, String.class);
    }

    /**
     * Обновляет персональную статистику владельца по теме после завершения сессии
     * одним upsert. Создаёт запись, если её ещё нет. Средний балл не хранится —
     * считается на чтении из totalScore/totalSessions ({@link MappingService}).
     */
    public void updateStats(String ownerId, TopicName topicName, ContentType contentType,
                            int sessionTotalQuestions, double sessionAverageScore) {
        log.debug("Updating topic stats for owner: {}, topic: {}, contentType: {}", ownerId, topicName, contentType);

        Query query = Query.query(
                Criteria.where(TopicStatsKeys.OWNER_ID).is(ownerId)
                        .and(TopicStatsKeys.TOPIC_NAME).is(topicName.name())
                        .and(TopicStatsKeys.CONTENT_TYPE).is(contentType)
        );

        mongoTemplate.upsert(query,
                buildStatsUpdate(ownerId, topicName, contentType, sessionTotalQuestions, sessionAverageScore),
                TopicStats.class);
    }

    private Update buildStatsUpdate(String ownerId, TopicName topicName, ContentType contentType,
                                    int sessionTotalQuestions, double sessionAverageScore) {
        return new Update()
                .inc(TopicStatsKeys.TOTAL_SESSIONS, 1)
                .inc(TopicStatsKeys.TOTAL_QUESTIONS, sessionTotalQuestions)
                .inc(TopicStatsKeys.TOTAL_SCORE, sessionAverageScore)
                .set(TopicStatsKeys.LAST_PRACTICED_AT, LocalDateTime.now())
                .setOnInsert(TopicStatsKeys.OWNER_ID, ownerId)
                .setOnInsert(TopicStatsKeys.TOPIC_NAME, topicName.name())
                .setOnInsert(TopicStatsKeys.CONTENT_TYPE, contentType);
    }
}
