package com.aijavamentor.service;

import com.aijavamentor.properties.QuizProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

/**
 * Сервис кэширования вопросов в Redis.
 * Использует ScoredSortedSet — хранит ID вопросов с usedCount как score.
 * Автоматическая сортировка по usedCount позволяет брать наименее используемый вопрос
 * без обращения к MongoDB.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionCacheService {

    private static final String CACHE_KEY_PREFIX = "questions:";

    private final RedissonClient redissonClient;
    private final QuizProperties quizProperties;

    /**
     * Возвращает ID вопроса с наименьшим usedCount из кэша.
     *
     * @param topicName название темы
     * @return ID вопроса или null если кэш пуст
     */
    public String getNextQuestionId(String topicName) {
        RScoredSortedSet<String> set = getSortedSet(topicName);
        if (set.isEmpty()) {
            log.debug("Cache miss for topic: {}", topicName);
            return null;
        }
        String questionId = set.first();
        log.debug("Cache hit for topic: {}, questionId: {}", topicName, questionId);
        return questionId;
    }

    /**
     * Добавляет вопросы в кэш с их текущим usedCount как score.
     *
     * @param topicName название темы
     * @param questions список пар (questionId, usedCount)
     */
    public void addQuestions(String topicName, List<QuestionScore> questions) {
        RScoredSortedSet<String> set = getSortedSet(topicName);
        questions.forEach(q -> set.add(q.usedCount(), q.questionId()));
        set.expire(Duration.ofDays(quizProperties.cacheTtlDays()));
        log.debug("Cached {} questions for topic: {}", questions.size(), topicName);
    }

    /**
     * Инкрементирует score (usedCount) вопроса в кэше.
     *
     * @param topicName  название темы
     * @param questionId идентификатор вопроса
     */
    public void incrementScore(String topicName, String questionId) {
        getSortedSet(topicName).addScore(questionId, 1);
        log.debug("Incremented score for question: {} in topic: {}", questionId, topicName);
    }

    /**
     * Инвалидирует кэш по теме.
     *
     * @param topicName название темы
     */
    public void evict(String topicName) {
        getSortedSet(topicName).delete();
        log.debug("Evicted cache for topic: {}", topicName);
    }

    private RScoredSortedSet<String> getSortedSet(String topicName) {
        return redissonClient.getScoredSortedSet(
                String.format("%s%s", CACHE_KEY_PREFIX, topicName)
        );
    }

    /**
     * Пара questionId — usedCount для кэширования.
     */
    public record QuestionScore(String questionId, int usedCount) {}
}