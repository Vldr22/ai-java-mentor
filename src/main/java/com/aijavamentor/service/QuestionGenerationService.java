package com.aijavamentor.service;

import com.aijavamentor.ai_client.AiClient;
import com.aijavamentor.ai_client.AiResponseParser;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.properties.QuizProperties;
import com.aijavamentor.properties.TopicsProperties;
import com.aijavamentor.repository.QuestionRepository;
import com.aijavamentor.service.cache.QuestionRankingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис наполнения пула вопросов по теме.
 * Генерирует новые вопросы через AI, если их не хватает, не превышая лимит темы,
 * и поддерживает актуальным кэш порядка вопросов в Redis для выборки в сессию.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionGenerationService {

    private final QuestionRepository questionRepository;
    private final AiClient aiClient;
    private final AiResponseParser aiResponseParser;
    private final QuizProperties quizProperties;
    private final TopicsProperties topicsProperties;
    private final QuestionRankingService rankingService;

    /**
     * Проверяет, что по теме достаточно вопросов и кэш порядка вопросов в Redis заполнен.
     * Если вопросов не хватает — генерирует ещё; если кэш пуст — восстанавливает его.
     *
     * @param topicName тема
     * @param count     необходимое количество вопросов
     */
    public void ensureAvailable(TopicName topicName, int count) {
        int total = questionRepository.countByTopicName(topicName.name());
        if (isRefillNeeded(total, count, topicName)) {
            refillQuestions(topicName);
        } else if (rankingService.isEmpty(topicName.name())) {
            rebuildRankingCache(topicName.name());
        }
    }

    /**
     * Удаляет все вопросы по теме из MongoDB и очищает кэш порядка вопросов в Redis.
     * Используется для сброса темы перед перегенерацией.
     *
     * @param topicName тема для очистки
     */
    public void deleteAllByTopic(TopicName topicName) {
        log.info("Deleting all questions for topic: {}", topicName);
        questionRepository.deleteByTopicName(topicName.name());
        rankingService.evict(topicName.name());
    }

    private boolean isRefillNeeded(long total, int count, TopicName topicName) {
        int limit = topicsProperties.theory().getLimitForTopic(topicName);
        if (total >= limit) {
            log.debug("Topic {} has reached its limit of {}, skipping generation", topicName, limit);
            return false;
        }
        return total < count || total < quizProperties.refillThreshold();
    }

    private void generateAndSaveBatch(TopicName topicName, int requestedSize) {
        int total = questionRepository.countByTopicName(topicName.name());
        int limit = topicsProperties.theory().getLimitForTopic(topicName);
        int remaining = limit - total;
        int size = Math.min(Math.min(requestedSize, quizProperties.maxBatchSize()), remaining);
        log.debug("Generating batch of {} questions for topic: {}", size, topicName);
        List<String> contents = aiResponseParser.parseQuestions(
                aiClient.generateQuestions(topicName.name(), size));
        List<Question> batch = contents.stream()
                .map(content -> Question.builder()
                        .topicName(topicName.name())
                        .content(content)
                        .usedCount(0)
                        .createdAt(LocalDateTime.now())
                        .build())
                .toList();
        questionRepository.saveAll(batch);
    }

    private void refillQuestions(TopicName topicName) {
        log.debug("Refilling questions for topic: {}", topicName);
        generateAndSaveBatch(topicName, quizProperties.batchSize());
        rebuildRankingCache(topicName.name());
    }

    private void rebuildRankingCache(String topicName) {
        List<Question> all = questionRepository.findByTopicName(topicName);
        rankingService.evict(topicName);
        cacheScores(topicName, all);
    }

    private void cacheScores(String topicName, List<Question> questions) {
        List<QuestionRankingService.QuestionScore> scores = questions.stream()
                .map(q -> new QuestionRankingService.QuestionScore(q.getId(), q.getUsedCount()))
                .toList();
        rankingService.addQuestions(topicName, scores);
    }
}
