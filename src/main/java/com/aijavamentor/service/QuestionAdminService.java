package com.aijavamentor.service;

import com.aijavamentor.constants.QuestionKeys;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.QuestionSortBy;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.internal.QuestionPoolQuery;
import com.aijavamentor.dto.internal.QuestionPoolStatus;
import com.aijavamentor.dto.internal.TopicScope;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.properties.PaginationProperties;
import com.aijavamentor.properties.TopicsProperties;
import com.aijavamentor.repository.QuestionRepository;
import com.aijavamentor.service.cache.QuestionCacheService;
import com.aijavamentor.service.cache.QuestionRankingService;
import com.aijavamentor.utils.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Просмотр пула вопросов для админки: поиск, сортировка, точечные операции по id, обзор по темам.
 */
@Service
@RequiredArgsConstructor
public class QuestionAdminService {

    private static final String COUNT_FIELD = "count";

    private final MongoTemplate mongoTemplate;
    private final PaginationProperties paginationProperties;
    private final QuestionRepository questionRepository;
    private final QuestionCacheService questionCacheService;
    private final QuestionRankingService rankingService;
    private final QuestionPoolService questionPoolService;
    private final TopicsProperties topicsProperties;

    /**
     * Постраничный просмотр пула вопросов темы по типу контента.
     * Поддерживает опциональный поиск по содержимому и сортировку по {@link QuestionSortBy}.
     */
    public Page<Question> findQuestions(QuestionPoolQuery poolQuery) {
        Sort sort = resolveSort(poolQuery.sortBy(), poolQuery.direction());
        Pageable pageable = PaginationUtils.toPageable(
                poolQuery.page(), poolQuery.size(), paginationProperties.defaultPageSize(), paginationProperties.maxPageSize(), sort);

        Query query = buildPoolQuery(poolQuery.topicName(), poolQuery.contentType(), poolQuery.search());

        long total = mongoTemplate.count(query, Question.class);
        List<Question> content = mongoTemplate.find(query.with(pageable), Question.class);

        return new PageImpl<>(content, pageable, total);
    }

    /**
     * Вопрос по id.
     */
    public Question getById(String questionId) {
        return questionRepository.findById(questionId)
                .orElseThrow(() -> ResourceNotFoundException.questionById(questionId));
    }

    /**
     * Удаляет вопрос из Mongo, кэша и рейтинга. Кэш/рейтинг чистятся первыми: осиротевшая
     * запись в Redis после удаления из Mongo опаснее неудалённого вопроса при сбое.
     */
    public void deleteById(String questionId) {
        Question question = getById(questionId);

        questionCacheService.evict(questionId);
        rankingService.removeQuestion(question.getTopicName().name(), question.getContentType(), questionId);

        questionRepository.deleteById(questionId);
    }

    /**
     * Состояние пула по всем темам и типам контента: сколько накоплено против лимита.
     * Количество считается агрегацией на стороне Mongo (без загрузки документов), лимиты — из конфига.
     */
    public List<QuestionPoolStatus> getPoolStatus() {
        Map<TopicScope, Long> counts = countQuestionsByTopic();

        return Arrays.stream(ContentType.values())
                .flatMap(contentType -> topicsProperties.configFor(contentType).topics().stream()
                        .map(topicName -> toPoolStatus(topicName, contentType, counts)))
                .toList();
    }

    private Map<TopicScope, Long> countQuestionsByTopic() {
        Aggregation aggregation = newAggregation(
                group(QuestionKeys.TOPIC_NAME, QuestionKeys.CONTENT_TYPE).count().as(COUNT_FIELD));

        return mongoTemplate.aggregate(aggregation, Question.class, Document.class)
                .getMappedResults().stream()
                .collect(Collectors.toMap(this::toTopicScope, doc -> doc.getInteger(COUNT_FIELD).longValue()));
    }

    private TopicScope toTopicScope(Document countResult) {
        Document groupKey = countResult.get("_id", Document.class);
        return new TopicScope(
                TopicName.valueOf(groupKey.getString(QuestionKeys.TOPIC_NAME)),
                ContentType.valueOf(groupKey.getString(QuestionKeys.CONTENT_TYPE)));
    }

    private QuestionPoolStatus toPoolStatus(TopicName topicName, ContentType contentType,
                                            Map<TopicScope, Long> counts) {
        int count = counts.getOrDefault(new TopicScope(topicName, contentType), 0L).intValue();
        int limit = questionPoolService.limitFor(topicName, contentType);
        return new QuestionPoolStatus(topicName, contentType, count, limit);
    }

    private Sort resolveSort(QuestionSortBy sortBy, Sort.Direction direction) {
        QuestionSortBy effectiveSortBy = Objects.requireNonNullElse(sortBy, QuestionSortBy.CREATED_AT);
        Sort.Direction effectiveDirection = PaginationUtils.resolveDirection(direction, Sort.Direction.DESC);
        return Sort.by(effectiveDirection, effectiveSortBy.getFieldName());
    }

    private Query buildPoolQuery(TopicName topicName, ContentType contentType, String search) {
        Criteria criteria = Criteria.where(QuestionKeys.TOPIC_NAME).is(topicName)
                .and(QuestionKeys.CONTENT_TYPE).is(contentType);

        if (search != null && !search.isBlank()) {
            criteria.and(QuestionKeys.CONTENT).regex(Pattern.quote(search), "i");
        }

        return Query.query(criteria);
    }
}