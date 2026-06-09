package com.aijavamentor.service.cache;

import com.aijavamentor.properties.QuizProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Сервис ранжирования вопросов по частоте использования.
 * Хранит questionId со score=usedCount в Redis ScoredSortedSet.
 * Позволяет выбирать наименее использованные вопросы для новой сессии.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionRankingService {

    private static final String KEY_PREFIX = "questions:";

    private final RedissonClient redissonClient;
    private final QuizProperties quizProperties;

    /**
     * Добавляет вопросы в рейтинг атомарно.
     */
    public void addQuestions(String topicName, List<QuestionScore> questions) {
        RScoredSortedSet<String> set = getSortedSet(topicName);
        Map<String, Double> scores = questions.stream()
                .collect(Collectors.toMap(
                        QuestionScore::questionId,
                        q -> (double) q.usedCount()
                ));
        set.addAll(scores);
        set.expire(Duration.ofDays(quizProperties.cacheTtlDays()));
        log.debug("Added {} questions to ranking for topic: {}", questions.size(), topicName);
    }

    /**
     * Выбирает N questionId с наименьшим usedCount для формирования сессии.
     */
    public List<String> getQuestionIdsForSession(String topicName, int count) {
        RScoredSortedSet<String> set = getSortedSet(topicName);
        if (set.isEmpty()) {
            log.debug("Ranking cache miss for topic: {}", topicName);
            return new ArrayList<>();
        }
        Collection<String> ids = set.valueRange(0, count - 1);
        log.debug("Selected {} question ids for session, topic: {}", ids.size(), topicName);
        return new ArrayList<>(ids);
    }

    /**
     * Инкрементирует score (usedCount) вопроса атомарно.
     */
    public void incrementScore(String topicName, String questionId) {
        getSortedSet(topicName).addScore(questionId, 1);
        log.debug("Incremented score for question: {} in topic: {}", questionId, topicName);
    }

    /**
     * Инвалидирует рейтинг по теме.
     */
    public void evict(String topicName) {
        getSortedSet(topicName).delete();
        log.debug("Evicted ranking for topic: {}", topicName);
    }

    public boolean isEmpty(String topicName) {
        return getSortedSet(topicName).isEmpty();
    }

    private RScoredSortedSet<String> getSortedSet(String topicName) {
        return redissonClient.getScoredSortedSet(KEY_PREFIX + topicName);
    }

    public record QuestionScore(String questionId, int usedCount) {}
}
