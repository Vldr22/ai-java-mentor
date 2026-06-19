package com.aijavamentor.service;

import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.constants.QuestionKeys;
import com.aijavamentor.dto.internal.QuestionStatsUpdate;
import com.aijavamentor.exception.InsufficientQuestionsException;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.properties.QuestionProperties;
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
 * (cache-aside Redis -> MongoDB) и обновление статистики использования.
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
    private final QuestionProperties questionProperties;

    /**
     * Возвращает вопрос по идентификатору из Redis, при miss — из MongoDB.
     *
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
     * @param topicName   тема
     * @param contentType тип контента
     * @param count       необходимое количество вопросов
     * @return список questionId для сессии
     */
    public List<String> prepareSessionQuestions(TopicName topicName, ContentType contentType, int count) {
        questionGenerationService.ensureAvailable(topicName, contentType, count);
        List<String> questionIds = rankingService.getQuestionIdsForSession(topicName.name(), contentType, count);
        if (questionIds.size() < count) {
            throw InsufficientQuestionsException.forTopic(topicName.name(), count, questionIds.size());
        }
        cacheQuestionObjects(questionIds);
        return questionIds;
    }

    /**
     * Возвращает следующий вопрос сессии по индексу totalQuestions.
     * Сначала пробует Redis, при miss — из MongoDB.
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
     */
    public void updateQuestionStats(QuestionStatsUpdate update) {
        Query query = Query.query(Criteria.where(QuestionKeys.ID).is(update.questionId()));
        Update mongoUpdate = new Update()
                .inc(QuestionKeys.USED_COUNT, 1)
                .set(QuestionKeys.LAST_USED_AT, LocalDateTime.now())
                .max(QuestionKeys.BEST_SCORE, update.score());

        Question before = mongoTemplate.findAndModify(query, mongoUpdate, Question.class);

        if (before == null) {
            return;
        }

        if (update.score() >= questionProperties.exemplaryMinScore() && update.score() > before.getBestScore()) {
            mongoTemplate.updateFirst(query, Update.update(QuestionKeys.BEST_ANSWER, update.userAnswer()), Question.class);
        }

        rankingService.incrementScore(update.topicName(), update.contentType(), update.questionId());
        log.debug("Updated stats for question: {}, usedCount: {}, score: {}",
                update.questionId(), before.getUsedCount() + 1, update.score());
    }

    private void cacheQuestionObjects(List<String> questionIds) {
        questionIds.forEach(id ->
                questionRepository.findById(id).ifPresent(questionCacheService::cache)
        );
    }
}
