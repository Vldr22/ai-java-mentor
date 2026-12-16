package com.aijavamentor.service.cache;

import com.aijavamentor.constants.CacheKeys;
import com.aijavamentor.domain.Question;
import com.aijavamentor.event.QuestionUsed;
import com.aijavamentor.properties.QuestionProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.redisson.client.RedisException;
import org.redisson.codec.TypedJsonJacksonCodec;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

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
    private final QuestionProperties questionProperties;
    private final TypedJsonJacksonCodec questionCodec;

    /**
     * Инвалидирует объект вопроса после фиксации статистики.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onQuestionUsed(QuestionUsed event) {
        try {
            evict(event.questionId());
        } catch (RedisException failure) {
            log.warn("Failed to evict question {} after stats update", event.questionId(), failure);
        }
    }

    /**
     * Сохраняет полный объект вопроса в Redis. Кэширование best-effort —
     * сбой записи логируется и не прерывает вызывающий код (вопрос остаётся в MongoDB).
     */
    public void cache(Question question) {
        try {
            bucket(question.getId()).set(question, Duration.ofDays(questionProperties.cacheTtlDays()));
        } catch (Exception e) {
            log.warn("Failed to cache question: {}", question.getId(), e);
        }
    }

    /**
     * Возвращает вопрос из Redis.
     * Optional.empty() при cache miss или повреждённой записи — fallback в MongoDB.
     */
    public Optional<Question> get(String questionId) {
        try {
            return Optional.ofNullable(bucket(questionId).get());
        } catch (Exception e) {
            log.warn("Failed to read question from cache: {}", questionId, e);
            return Optional.empty();
        }
    }

    /**
     * Удаляет вопрос из кэша. В отличие от {@link #cache}, не best-effort — исключение
     * пробрасывается: при удалении вопроса осиротевший кэш опаснее провалившейся операции.
     */
    public void evict(String questionId) {
        bucket(questionId).delete();
    }

    private RBucket<Question> bucket(String questionId) {
        return redissonClient.getBucket(CacheKeys.question(questionId), questionCodec);
    }
}
