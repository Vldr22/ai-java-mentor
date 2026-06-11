package com.aijavamentor.service;

import com.aijavamentor.ai_client.AiClient;
import com.aijavamentor.ai_client.AiResponseParser;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.exception.InsufficientQuestionsException;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.properties.QuizProperties;
import com.aijavamentor.properties.TopicsProperties;
import com.aijavamentor.repository.QuestionRepository;
import com.aijavamentor.service.cache.QuestionCacheService;
import com.aijavamentor.service.cache.QuestionRankingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис для управления вопросами.
 * Отвечает за подготовку уникальных вопросов для сессии,
 * генерацию новых вопросов через AI и обновление статистики использования.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final AiClient aiClient;
    private final QuizProperties quizProperties;
    private final TopicsProperties topicsProperties;
    private final QuestionRankingService rankingService;
    private final QuestionCacheService questionCacheService;
    private final AiResponseParser aiResponseParser;

    /**
     * Возвращает вопрос по идентификатору из Redis, при miss — из MongoDB.
     */
    public Question getQuestionById(String questionId) {
        return questionCacheService.get(questionId)
                .orElseGet(() -> questionRepository.findById(questionId)
                        .orElseThrow(() -> ResourceNotFoundException.questionById(questionId)));
    }

    /**
     * Подготавливает список уникальных ID вопросов для новой сессии.
     * Обеспечивает достаточное количество вопросов в базе не превышая лимит темы,
     * выбирает наименее использованные из Redis и кэширует полные объекты.
     *
     * @param topicName тема
     * @param count     необходимое количество вопросов
     * @return список questionId для сессии
     */
    public List<String> prepareSessionQuestions(TopicName topicName, int count) {
        ensureSufficientQuestions(topicName, count);
        List<String> questionIds = rankingService.getQuestionIdsForSession(topicName.name(), count);
        if (questionIds.size() < count) {
            throw InsufficientQuestionsException.forTopic(topicName.name(), count, questionIds.size());
        }
        cacheQuestionObjects(questionIds);
        return questionIds;
    }

    /**
     * Возвращает следующий вопрос сессии по индексу totalQuestions.
     * Сначала пробует Redis, при miss — MongoDB.
     *
     * @param session текущая сессия
     * @return вопрос
     */
    public Question getQuestionForSession(Session session) {
        List<String> questionIds = session.getQuestionIds();
        String questionId = questionIds.get(session.getTotalQuestions());
        return getQuestionById(questionId);
    }

    /**
     * Обновляет статистику использования вопроса после ответа пользователя.
     * Инкрементирует usedCount, обновляет лучший результат если score выше,
     * синхронизирует score в Redis.
     *
     * @param questionId идентификатор вопроса
     * @param topicName  название темы
     * @param score      балл за текущий ответ (0 для FLASHCARD)
     * @param userAnswer текст ответа (null для FLASHCARD)
     */
    public void updateQuestionStats(String questionId, String topicName, int score, String userAnswer) {
        questionRepository.findById(questionId).ifPresent(question -> {
            question.setUsedCount(question.getUsedCount() + 1);
            question.setLastUsedAt(LocalDateTime.now());
            if (score > question.getBestScore()) {
                question.setBestScore(score);
                question.setBestAnswer(userAnswer);
            }
            questionRepository.save(question);
            rankingService.incrementScore(topicName, questionId);
            log.debug("Updated stats for question: {}, usedCount: {}, score: {}",
                    questionId, question.getUsedCount(), score);
        });
    }

    /**
     * Удаляет все вопросы по теме из MongoDB и инвалидирует Redis кэш.
     * Используется для сброса темы перед перегенерацией.
     *
     * @param topicName тема для очистки
     */
    public void deleteAllByTopic(TopicName topicName) {
        log.info("Deleting all questions for topic: {}", topicName);
        questionRepository.deleteByTopicName(topicName.name());
        rankingService.evict(topicName.name());
    }

    private void ensureSufficientQuestions(TopicName topicName, int count) {
        int total = questionRepository.countByTopicName(topicName.name());
        if (isRefillNeeded(total, count, topicName)) {
            refillQuestions(topicName);
        } else if (rankingService.isEmpty(topicName.name())) {
            rebuildRankingCache(topicName.name());
        }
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

    private void cacheScores(String topicName, List<Question> questions) {
        List<QuestionRankingService.QuestionScore> scores = questions.stream()
                .map(q -> new QuestionRankingService.QuestionScore(q.getId(), q.getUsedCount()))
                .toList();
        rankingService.addQuestions(topicName, scores);
    }

    private void cacheQuestionObjects(List<String> questionIds) {
        questionIds.forEach(id ->
                questionRepository.findById(id).ifPresent(questionCacheService::cache)
        );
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
}