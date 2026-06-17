package com.aijavamentor.service;

import com.aijavamentor.domain.TopicStats;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.repository.TopicStatsRepository;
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
import java.util.Objects;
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

    public List<TopicStats> getAllStats(ContentType contentType) {
        return topicStatsRepository.findAllByContentType(contentType);
    }

    /**
     * Атомарно обновляет статистику по теме после завершения сессии.
     * Создаёт запись если её ещё нет.
     *
     * @param topicName             тема
     * @param sessionTotalQuestions количество вопросов в сессии
     * @param averageScore          средний балл завершённой сессии
     */
    public void updateStats(TopicName topicName, ContentType contentType, int sessionTotalQuestions, double averageScore) {
        log.debug("Updating topic stats for: {}, contentType: {}", topicName, contentType);
        Query query = Query.query(
                Criteria.where("topicName").is(topicName.name())
                        .and("contentType").is(contentType)
        );
        Update update = new Update()
                .inc("totalSessions", 1)
                .inc("totalQuestions", sessionTotalQuestions)
                .inc("totalScore", averageScore)
                .set("lastPracticedAt", LocalDateTime.now())
                .setOnInsert("topicName", topicName.name())
                .setOnInsert("contentType", contentType);

        TopicStats updated = mongoTemplate.findAndModify(query, update,
                FindAndModifyOptions.options().returnNew(true).upsert(true), TopicStats.class);

        Objects.requireNonNull(updated);

        mongoTemplate.updateFirst(query,
                Update.update("averageScore", calculateAverage(updated.getTotalScore(), updated.getTotalSessions())),
                TopicStats.class);
    }

    /**
     * Возвращает статистику по теме.
     *
     * @param topicName название темы
     * @return статистика или empty если нет данных
     */
    public Optional<TopicStats> getStats(String topicName, ContentType contentType) {
        return topicStatsRepository.findByTopicNameAndContentType(topicName, contentType);
    }

    private double calculateAverage(double totalScore, int totalSessions) {
        return Math.round(totalScore / totalSessions * 100.0) / 100.0;
    }
}