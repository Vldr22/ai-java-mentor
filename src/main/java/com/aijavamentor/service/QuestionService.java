package com.aijavamentor.service;

import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.exception.InsufficientQuestionsException;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.properties.QuizProperties;
import com.aijavamentor.repository.QuestionRepository;
import com.aijavamentor.service.cache.QuestionCacheService;
import com.aijavamentor.service.cache.QuestionRankingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис доступа к вопросам в рамках сессии.
 * Отвечает за подготовку списка вопросов для сессии, выдачу вопросов
 * (cache-aside Redis → MongoDB) и обновление статистики использования.
 * Наполнение пула вопросов делегируется {@link QuestionGenerationService}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final QuestionRankingService rankingService;
    private final QuestionCacheService questionCacheService;
    private final QuestionGenerationService questionGenerationService;
    private final MongoTemplate mongoTemplate;
    private final QuizProperties quizProperties;

    /**
     * Возвращает вопрос по идентификатору из Redis, при miss — из MongoDB.
     *
     * @param questionId идентификатор вопроса
     * @return вопрос
     * @throws com.aijavamentor.exception.ResourceNotFoundException если вопрос не найден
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
        questionGenerationService.ensureAvailable(topicName, count);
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
     * Атомарно обновляет статистику использования вопроса после ответа пользователя.
     * Инкрементирует usedCount, обновляет лучший результат если score выше,
     * синхронизирует score в Redis.
     * Вопрос — общий ресурс пула: на него параллельно отвечают разные пользователи,
     * read-modify-save здесь привёл бы к потере обновлений usedCount.
     *
     * @param questionId идентификатор вопроса
     * @param topicName  название темы
     * @param score      балл за текущий ответ (0 для FLASHCARD)
     * @param userAnswer текст ответа (null для FLASHCARD)
     */
    public void updateQuestionStats(String questionId, String topicName, int score, String userAnswer) {
        Query query = Query.query(Criteria.where("_id").is(questionId));
        Update update = new Update()
                .inc("usedCount", 1)
                .set("lastUsedAt", LocalDateTime.now())
                .max("bestScore", score);

        Question before = mongoTemplate.findAndModify(query, update, Question.class);
        if (before == null) {
            return;
        }
        if (score >= quizProperties.exemplaryMinScore() && score > before.getBestScore()) {
            mongoTemplate.updateFirst(query, Update.update("bestAnswer", userAnswer), Question.class);
        }
        rankingService.incrementScore(topicName, questionId);
        log.debug("Updated stats for question: {}, usedCount: {}, score: {}",
                questionId, before.getUsedCount() + 1, score);
    }

    private void cacheQuestionObjects(List<String> questionIds) {
        questionIds.forEach(id ->
                questionRepository.findById(id).ifPresent(questionCacheService::cache)
        );
    }
}
