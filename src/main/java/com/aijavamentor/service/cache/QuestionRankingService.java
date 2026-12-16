package com.aijavamentor.service.cache;

import com.aijavamentor.constants.CacheKeys;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.event.QuestionUsed;
import com.aijavamentor.properties.QuestionProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RScoredSortedSet;
import org.redisson.api.RedissonClient;
import org.redisson.client.RedisException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Сервис ранжирования вопросов по частоте использования.
 * Позволяет выбирать наименее использованные вопросы для новой сессии.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionRankingService {

    private final RedissonClient redissonClient;
    private final QuestionProperties questionProperties;

    /**
     * Обновляет рейтинг Redis после фиксации статистики в MongoDB.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onQuestionUsed(QuestionUsed event) {
        try {
            incrementScore(event.topicName(), event.contentType(), event.questionId());
        } catch (RedisException failure) {
            log.warn("Failed to refresh ranking for question {}", event.questionId(), failure);
        }
    }

    /**
     * Добавляет вопросы в рейтинг атомарно.
     */
    public void addQuestions(String topicName, ContentType contentType, Map<String, Integer> questions) {
        RScoredSortedSet<String> set = getSortedSet(topicName, contentType);

        Map<String, Double> scores = questions.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().doubleValue()
                ));

        set.addAll(scores);
        set.expire(Duration.ofDays(questionProperties.cacheTtlDays()));
    }

    /**
     * Пересобирает рейтинг темы: удаляет старый и заполняет переданными вопросами.
     */
    public void replace(String topicName, ContentType contentType, Map<String, Integer> questions) {
        remove(topicName, contentType);
        addQuestions(topicName, contentType, questions);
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
        return new ArrayList<>(ids);
    }

    /**
     * Инкрементирует score (usedCount) вопроса атомарно.
     */
    public void incrementScore(String topicName, ContentType contentType, String questionId) {
        getSortedSet(topicName, contentType).addScore(questionId, 1);
    }

    public boolean isEmpty(String topicName, ContentType contentType) {
        return getSortedSet(topicName, contentType).isEmpty();
    }

    /**
     * Удаляет рейтинг темы по типу контента.
     */
    public void remove(String topicName, ContentType contentType) {
        getSortedSet(topicName, contentType).delete();
    }

    /**
     * Удаляет один вопрос из рейтинга темы.
     */
    public void removeQuestion(String topicName, ContentType contentType, String questionId) {
        getSortedSet(topicName, contentType).remove(questionId);
    }

    private RScoredSortedSet<String> getSortedSet(String topicName, ContentType contentType) {
        return redissonClient.getScoredSortedSet(CacheKeys.ranking(topicName, contentType));
    }

}
