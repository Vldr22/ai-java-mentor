package com.aijavamentor.service;

import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.SessionStatus;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.constants.QuestionKeys;
import com.aijavamentor.dto.internal.QuestionStatsUpdate;
import com.aijavamentor.event.QuestionUsed;
import com.aijavamentor.exception.InsufficientQuestionsException;
import com.aijavamentor.exception.InvalidSessionStateException;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.properties.QuestionProperties;
import com.aijavamentor.repository.QuestionRepository;
import com.aijavamentor.service.cache.QuestionCacheService;
import com.aijavamentor.service.cache.QuestionRankingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис доступа к вопросам в рамках сессии.
 * Отвечает за подготовку списка вопросов для сессии, выдачу вопросов
 * (вопросы в Redis -> MongoDB) и обновление статистики использования.
 * Наполнение пула вопросов делегируется {@link QuestionPoolService}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final QuestionRankingService rankingService;
    private final QuestionCacheService questionCacheService;
    private final QuestionPoolService questionPoolService;
    private final MongoTemplate mongoTemplate;
    private final QuestionProperties questionProperties;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Вопрос по id: сначала Redis, при промахе — MongoDB.
     */
    public Question getQuestionById(String questionId) {
        return questionCacheService.get(questionId)
                .orElseGet(() -> questionRepository.findById(questionId)
                        .orElseThrow(() -> ResourceNotFoundException.questionById(questionId)));
    }

    /**
     * Готовит id вопросов для сессии: добирает пул при нехватке, берёт наименее
     * использованные и кэширует их объекты.
     */
    public List<String> prepareSessionQuestions(TopicName topicName, ContentType contentType, int count) {
        questionPoolService.ensureAvailable(topicName, contentType, count);
        List<String> questionIds = rankingService.getQuestionIdsForSession(topicName.name(), contentType, count);

        if (questionIds.size() < count) {
            throw InsufficientQuestionsException.forTopic(topicName.name(), count, questionIds.size());
        }

        cacheQuestionObjects(questionIds);
        return questionIds;
    }

    /**
     * Следующий вопрос сессии — по числу уже отвеченных.
     */
    public Question getQuestionForSession(Session session) {
        List<String> questionIds = requireReadyQuestionIds(session);
        String questionId = questionIds.get(session.getTotalQuestions());
        return getQuestionById(questionId);
    }

    /**
     * Проверяет, что сессия не завершена и в ней остались подготовленные вопросы.
     */
    private List<String> requireReadyQuestionIds(Session session) {
        if (session.getStatus() == SessionStatus.FINISHED) {
            throw InvalidSessionStateException.alreadyFinished(session.getId());
        }

        List<String> questionIds = session.getQuestionIds();

        if (questionIds == null) {
            throw InvalidSessionStateException.notPrepared(session.getId());
        }

        if (session.getTotalQuestions() >= questionIds.size()) {
            throw InvalidSessionStateException.questionsExhausted(session.getId());
        }

        return questionIds;
    }

    /**
     * Обновляет статистику вопроса после ответа: usedCount, время, лучший балл и эталонный ответ.
     * Через findAndModify, а не read-modify-save: вопрос — общий ресурс пула, при параллельных
     * ответах иначе терялись бы инкременты usedCount.
     */
    @Transactional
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

        eventPublisher.publishEvent(new QuestionUsed(update.topicName(), update.contentType(), update.questionId()));
        log.debug("Updated stats for question: {}, usedCount: {}, score: {}",
                update.questionId(), before.getUsedCount() + 1, update.score());
    }

    private void cacheQuestionObjects(List<String> questionIds) {
        questionRepository.findAllById(questionIds).forEach(questionCacheService::cache);
    }
}
