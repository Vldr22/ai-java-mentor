package com.aijavamentor.service;

import com.aijavamentor.constants.CacheKeys;
import com.aijavamentor.constants.ErrorMessages;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.exception.InvalidLearningRequestException;
import com.aijavamentor.properties.QuestionProperties;
import com.aijavamentor.properties.TopicsProperties;
import com.aijavamentor.repository.QuestionRepository;
import com.aijavamentor.service.cache.QuestionCacheService;
import com.aijavamentor.service.cache.QuestionRankingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Управление пулом вопросов по теме и типу контента: доливает при нехватке (не превышая
 * лимит), генерацию делегирует {@link QuestionGenerator}, держит актуальным рейтинг вопросов в Redis.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionPoolService {

    private static final long GENERATION_LOCK_WAIT_SECONDS = 20;

    private final QuestionRepository questionRepository;
    private final QuestionGenerator questionGenerator;
    private final QuestionProperties questionProperties;
    private final TopicsProperties topicsProperties;
    private final QuestionRankingService rankingService;
    private final QuestionCacheService questionCacheService;
    private final RedissonClient redissonClient;
    private final BudgetService budgetService;

    /**
     * Гарантирует, что по теме хватает вопросов и рейтинг в Redis заполнен:
     * при нехватке доливает, при пустом рейтинге восстанавливает.
     */
    public void ensureAvailable(TopicName topicName, ContentType contentType, int count) {
        int total = questionRepository.countByTopicNameAndContentType(topicName, contentType);
        if (isRefillNeeded(total, count, topicName, contentType)) {
            refillUnderLock(topicName, contentType, count);
        } else if (rankingService.isEmpty(topicName.name(), contentType)) {
            rebuildRankingCache(topicName, contentType);
        }
    }

    /**
     * Удаляет вопросы темы по типу контента из Mongo, кэша и рейтинга.
     * Кэш чистится первым: осиротевшая запись в Redis опаснее неудалённого вопроса при сбое.
     */
    public void deleteByTopic(TopicName topicName, ContentType contentType) {
        List<String> questionIds = questionRepository.findByTopicNameAndContentType(topicName, contentType)
                .stream()
                .map(Question::getId)
                .toList();

        questionIds.forEach(questionCacheService::evict);
        rankingService.remove(topicName.name(), contentType);
        questionRepository.deleteByTopicNameAndContentType(topicName, contentType);
    }

    /**
     * Долив пула под блокировкой: по теме одновременно генерирует только один поток,
     * остальные ждут и, увидев уже наполненный пул, генерацию не запускают.
     * Повторная проверка под блокировкой — вдруг пул успел наполнить другой поток.
     */
    private void refillUnderLock(TopicName topicName, ContentType contentType, int count) {
        RLock lock = redissonClient.getLock(CacheKeys.generationLock(topicName, contentType));
        boolean acquired = false;
        try {
            acquired = lock.tryLock(GENERATION_LOCK_WAIT_SECONDS, TimeUnit.SECONDS);
            if (!acquired) {
                log.warn("Could not acquire generation lock for topic: {}, contentType: {} — skipping refill",
                        topicName, contentType);
                return;
            }
            refillOrRebuild(topicName, contentType, count);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Interrupted while waiting for generation lock, topic: {}, contentType: {}", topicName, contentType);
        } finally {
            if (acquired && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private void refillOrRebuild(TopicName topicName, ContentType contentType, int count) {
        int total = questionRepository.countByTopicNameAndContentType(topicName, contentType);
        if (isRefillNeeded(total, count, topicName, contentType)) {
            refillQuestions(topicName, contentType, count);
        } else if (rankingService.isEmpty(topicName.name(), contentType)) {
            rebuildRankingCache(topicName, contentType);
        }
    }

    private boolean isRefillNeeded(long total, int count, TopicName topicName, ContentType contentType) {
        int limit = limitFor(topicName, contentType);

        if (total >= limit) {
            log.debug("Topic {} ({}) has reached its limit of {}, skipping generation", topicName, contentType, limit);
            return false;
        }

        return total < count || total < generationConfigFor(contentType).refillThreshold();
    }

    private int generateAndSaveBatch(TopicName topicName, ContentType contentType, int requestedSize) {
        budgetService.enforceBudget();

        int size = batchSize(topicName, contentType, requestedSize);
        List<Question> batch = questionGenerator.generate(topicName, contentType, size);
        questionRepository.saveAll(batch);
        return batch.size();
    }

    private int batchSize(TopicName topicName, ContentType contentType, int requestedSize) {
        int total = questionRepository.countByTopicNameAndContentType(topicName, contentType);
        int remaining = limitFor(topicName, contentType) - total;
        return Math.min(Math.min(requestedSize, generationConfigFor(contentType).maxBatchSize()), remaining);
    }

    /**
     * Доливает пул батчами, пока не хватит на сессию и на порог поддержания.
     * Пустой батч прерывает долив: модель могла вернуть меньше запрошенного,
     * повторять вызов с тем же результатом бессмысленно.
     */
    private void refillQuestions(TopicName topicName, ContentType contentType, int count) {
        log.debug("Refilling questions for topic: {}, contentType: {}", topicName, contentType);

        int target = Math.max(count, generationConfigFor(contentType).refillThreshold());
        int limit = limitFor(topicName, contentType);
        int total = (int) questionRepository.countByTopicNameAndContentType(topicName, contentType);

        while (total < target && total < limit) {
            int added = generateAndSaveBatch(topicName, contentType, generationConfigFor(contentType).batchSize());
            if (added == 0) {
                log.warn("Generation returned no questions for topic: {}, contentType: {} - refill stopped",
                        topicName, contentType);
                break;
            }
            total += added;
        }

        rebuildRankingCache(topicName, contentType);
    }

    private void rebuildRankingCache(TopicName topicName, ContentType contentType) {
        List<Question> questions = questionRepository.findByTopicNameAndContentType(topicName, contentType);

        Map<String, Integer> scores = questions.stream()
                .collect(Collectors.toMap(Question::getId, Question::getUsedCount));

        rankingService.replace(topicName.name(), contentType, scores);
    }

    private QuestionProperties.GenerationConfig generationConfigFor(ContentType contentType) {
        return switch (contentType) {
            case THEORY -> questionProperties.theory();
            case CODE_REVIEW -> questionProperties.codeReview();
        };
    }

    /**
     * Настроенный лимит вопросов темы по типу контента (из {@code topics.yml}).
     */
    public int limitFor(TopicName topicName, ContentType contentType) {
        return topicsProperties.configFor(contentType).limitFor(topicName)
                .orElseThrow(() -> new IllegalStateException(
                        ErrorMessages.TOPIC_NOT_SUPPORTED + topicName));
    }

    /**
     * Отвергает пару, которой нет в topics.yml: пул для неё не предусмотрен,
     * а генерация стоит денег.
     */
    public void enforceSupported(TopicName topicName, ContentType contentType) {
        if (!topicsProperties.configFor(contentType).supports(topicName)) {
            throw InvalidLearningRequestException.topicNotSupported(topicName, contentType);
        }
    }
}
