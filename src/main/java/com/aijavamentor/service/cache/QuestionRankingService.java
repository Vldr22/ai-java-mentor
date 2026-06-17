package com.aijavamentor.service.cache;

import com.aijavamentor.constants.CacheConstants;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.properties.QuizProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Сервис ранжирования вопросов по частоте использования.
 * Хранит questionId со score=usedCount в Redis ScoredSortedSet.
 * Ключ: {@code questions:{topicName}:{contentType}}.
 * Позволяет выбирать наименее использованные вопросы для новой сессии.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionRankingService {

    private final RedissonClient redissonClient;
    private final QuizProperties quizProperties;

    /**
     * Добавляет вопросы в рейтинг атомарно.
     */
    public void addQuestions(String topicName, ContentType contentType, List<QuestionScore> questions) {
        RScoredSortedSet<String> set = getSortedSet(topicName, contentType);
        Map<String, Double> scores = questions.stream()
                .collect(Collectors.toMap(
                        QuestionScore::questionId,
                        q -> (double) q.usedCount()
                ));
        set.addAll(scores);
        set.expire(Duration.ofDays(quizProperties.cacheTtlDays()));
        log.debug("Added {} questions to ranking for topic: {}, contentType: {}", questions.size(), topicName, contentType);
    }

    /**
     * Выбирает N questionId с наименьшим usedCount для формирования сессии.
     */
    public List<String> getQuestionIdsForSession(String topicName, ContentType contentType, int count) {
        RScoredSortedSet<String> set = getSortedSet(topicName, contentType);
        if (set.isEmpty()) {
            log.debug("Ranking cache miss for topic: {}, contentType: {}", topicName, contentType);
            return new ArrayList<>();
        }
        Collection<String> ids = set.valueRange(0, count - 1);
        log.debug("Selected {} question ids for session, topic: {}, contentType: {}", ids.size(), topicName, contentType);
        return new ArrayList<>(ids);
    }

    /**
     * Инкрементирует score (usedCount) вопроса атомарно.
     */
    public void incrementScore(String topicName, ContentType contentType, String questionId) {
        getSortedSet(topicName, contentType).addScore(questionId, 1);
        log.debug("Incremented score for question: {} in topic: {}, contentType: {}", questionId, topicName, contentType);
    }

    /**
     * Инвалидирует рейтинг по теме и типу контента.
     */
    public void evict(String topicName, ContentType contentType) {
        getSortedSet(topicName, contentType).delete();
        log.debug("Evicted ranking for topic: {}, contentType: {}", topicName, contentType);
    }

    /**
     * Инвалидирует рейтинг по теме для всех типов контента.
     * Используется при admin-удалении темы целиком.
     */
    public void evictAll(String topicName) {
        Arrays.stream(ContentType.values()).forEach(ct -> evict(topicName, ct));
    }

    public boolean isEmpty(String topicName, ContentType contentType) {
        return getSortedSet(topicName, contentType).isEmpty();
    }

    private RScoredSortedSet<String> getSortedSet(String topicName, ContentType contentType) {
        return redissonClient.getScoredSortedSet(
                CacheConstants.QUESTION_RANKING_KEY + topicName + ":" + contentType.name());
    }

    public record QuestionScore(String questionId, int usedCount) {}
}
