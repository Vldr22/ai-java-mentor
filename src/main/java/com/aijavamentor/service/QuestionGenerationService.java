package com.aijavamentor.service;

import com.aijavamentor.ai_client.AiClient;
import com.aijavamentor.ai_client.AiResponseParser;
import com.aijavamentor.constants.CacheConstants;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.properties.QuizProperties;
import com.aijavamentor.properties.TopicsProperties;
import com.aijavamentor.repository.QuestionRepository;
import com.aijavamentor.service.cache.QuestionRankingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Сервис наполнения пула вопросов по теме и типу контента.
 * Генерирует новые вопросы через AI, если их не хватает, не превышая лимит темы,
 * и поддерживает актуальным кэш порядка вопросов в Redis для выборки в сессию.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionGenerationService {

    private static final long GENERATION_LOCK_WAIT_SECONDS = 20;

    private final QuestionRepository questionRepository;
    private final AiClient aiClient;
    private final AiResponseParser aiResponseParser;
    private final QuizProperties quizProperties;
    private final TopicsProperties topicsProperties;
    private final QuestionRankingService rankingService;
    private final RedissonClient redissonClient;

    /**
     * Проверяет, что по теме и типу контента достаточно вопросов и кэш порядка вопросов в Redis заполнен.
     * Если вопросов не хватает — генерирует ещё под локом; если кэш пуст — восстанавливает его.
     */
    public void ensureAvailable(TopicName topicName, ContentType contentType, int count) {
        int total = questionRepository.countByTopicNameAndContentType(topicName.name(), contentType);
        if (isRefillNeeded(total, count, topicName, contentType)) {
            refillUnderLock(topicName, contentType, count);
        } else if (rankingService.isEmpty(topicName.name(), contentType)) {
            rebuildRankingCache(topicName.name(), contentType);
        }
    }

    /**
     * Удаляет все вопросы по теме из MongoDB и очищает кэш порядка вопросов в Redis
     * для всех типов контента. Используется для сброса темы перед перегенерацией.
     */
    public void deleteAllByTopic(TopicName topicName) {
        log.info("Deleting all questions for topic: {}", topicName);
        questionRepository.deleteByTopicName(topicName.name());
        rankingService.evictAll(topicName.name());
    }

    /**
     * Долив пула под распределённым локом — single-flight на {@code (topic, contentType)}.
     * Первый поток генерирует, остальные ждут и после освобождения видят наполненный пул
     * (double-check внутри лока) и генерацию не запускают. Защита от параллельных батчей
     * генерации при одновременных стартах сессий.
     */
    private void refillUnderLock(TopicName topicName, ContentType contentType, int count) {
        RLock lock = redissonClient.getLock(lockKey(topicName, contentType));
        boolean acquired = false;
        try {
            acquired = lock.tryLock(GENERATION_LOCK_WAIT_SECONDS, TimeUnit.SECONDS);
            if (!acquired) {
                log.warn("Could not acquire generation lock for topic: {}, contentType: {} — skipping refill",
                        topicName, contentType);
                return;
            }
            int total = questionRepository.countByTopicNameAndContentType(topicName.name(), contentType);
            if (isRefillNeeded(total, count, topicName, contentType)) {
                refillQuestions(topicName, contentType);
            } else if (rankingService.isEmpty(topicName.name(), contentType)) {
                rebuildRankingCache(topicName.name(), contentType);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Interrupted while waiting for generation lock, topic: {}, contentType: {}", topicName, contentType);
        } finally {
            if (acquired && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private String lockKey(TopicName topicName, ContentType contentType) {
        return CacheConstants.GENERATION_LOCK_KEY + topicName.name() + ":" + contentType.name();
    }

    private boolean isRefillNeeded(long total, int count, TopicName topicName, ContentType contentType) {
        int limit = limitFor(topicName, contentType);
        if (total >= limit) {
            log.debug("Topic {} ({}) has reached its limit of {}, skipping generation", topicName, contentType, limit);
            return false;
        }
        return total < count || total < generationConfigFor(contentType).refillThreshold();
    }

    private void generateAndSaveBatch(TopicName topicName, ContentType contentType, int requestedSize) {
        int total = questionRepository.countByTopicNameAndContentType(topicName.name(), contentType);
        int limit = limitFor(topicName, contentType);
        int remaining = limit - total;
        int size = Math.min(Math.min(requestedSize, generationConfigFor(contentType).maxBatchSize()), remaining);
        log.debug("Generating batch of {} questions for topic: {}, contentType: {}", size, topicName, contentType);
        List<String> contents = aiResponseParser.parseQuestions(
                aiClient.generateQuestions(topicName.name(), contentType, size));
        List<Question> batch = contents.stream()
                .map(content -> Question.builder()
                        .topicName(topicName.name())
                        .contentType(contentType)
                        .content(content)
                        .usedCount(0)
                        .createdAt(LocalDateTime.now())
                        .build())
                .toList();
        questionRepository.saveAll(batch);
    }

    private void refillQuestions(TopicName topicName, ContentType contentType) {
        log.debug("Refilling questions for topic: {}, contentType: {}", topicName, contentType);
        generateAndSaveBatch(topicName, contentType, generationConfigFor(contentType).batchSize());
        rebuildRankingCache(topicName.name(), contentType);
    }

    private void rebuildRankingCache(String topicName, ContentType contentType) {
        List<Question> all = questionRepository.findByTopicNameAndContentType(topicName, contentType);
        rankingService.evict(topicName, contentType);
        cacheScores(topicName, contentType, all);
    }

    private void cacheScores(String topicName, ContentType contentType, List<Question> questions) {
        List<QuestionRankingService.QuestionScore> scores = questions.stream()
                .map(q -> new QuestionRankingService.QuestionScore(q.getId(), q.getUsedCount()))
                .toList();
        rankingService.addQuestions(topicName, contentType, scores);
    }

    private QuizProperties.GenerationConfig generationConfigFor(ContentType contentType) {
        return switch (contentType) {
            case THEORY -> quizProperties.theory();
            case CODE_REVIEW -> quizProperties.codeReview();
        };
    }

    private int limitFor(TopicName topicName, ContentType contentType) {
        return switch (contentType) {
            case THEORY -> topicsProperties.theory().getLimitForTopic(topicName);
            case CODE_REVIEW -> topicsProperties.codeReview().getLimitForTopic(topicName);
        };
    }
}
