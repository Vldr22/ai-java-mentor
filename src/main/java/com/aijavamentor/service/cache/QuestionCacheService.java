package com.aijavamentor.service.cache;

import com.aijavamentor.constants.CacheConstants;
import com.aijavamentor.domain.Question;
import com.aijavamentor.properties.QuizProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

import java.time.Duration;
import java.util.Optional;

/**
 * Сервис кэширования полных объектов вопросов в Redis.
 * Позволяет отдавать вопросы без обращения к MongoDB.
 * При cache miss вызывающий код должен обратиться в MongoDB.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionCacheService {

    private final RedissonClient redissonClient;
    private final QuizProperties quizProperties;
    private final ObjectMapper objectMapper;

    /**
     * Сохраняет полный объект вопроса в Redis.
     */
    public void cache(Question question) {
        try {
            String json = objectMapper.writeValueAsString(question);
            RBucket<String> bucket = redissonClient.getBucket(CacheConstants.QUESTION_CACHE_KEY + question.getId());
            bucket.set(json, Duration.ofDays(quizProperties.cacheTtlDays()));
            log.debug("Cached question: {}", question.getId());
        } catch (Exception e) {
            log.warn("Failed to cache question: {}", question.getId(), e);
        }
    }

    /**
     * Возвращает вопрос из Redis.
     * Optional.empty() при cache miss или ошибке десериализации — fallback в MongoDB.
     */
    public Optional<Question> get(String questionId) {
        try {
            RBucket<String> bucket = redissonClient.getBucket(CacheConstants.QUESTION_CACHE_KEY + questionId);
            String json = bucket.get();
            if (json == null) {
                log.debug("Cache miss: {}", questionId);
                return Optional.empty();
            }
            log.debug("Cache hit: {}", questionId);
            return Optional.of(objectMapper.readValue(json, Question.class));
        } catch (Exception e) {
            log.warn("Failed to deserialize question: {}", questionId, e);
            return Optional.empty();
        }
    }
}
