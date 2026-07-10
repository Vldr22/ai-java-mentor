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
import com.aijavamentor.repository.QuestionRepository;
import com.aijavamentor.service.cache.QuestionCacheService;
import com.aijavamentor.service.cache.QuestionRankingService;
import com.aijavamentor.utils.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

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

    private final MongoTemplate mongoTemplate;
    private final PaginationProperties paginationProperties;
    private final QuestionRepository questionRepository;
    private final QuestionCacheService questionCacheService;
    private final QuestionRankingService rankingService;
    private final QuestionPoolService questionPoolService;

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
     * Количество вопросов забирается одним запросом (проекция без содержимого), лимиты — из конфига.
     */
    public List<QuestionPoolStatus> getPoolStatus() {
        Map<TopicScope, Long> counts = countQuestionsByTopic();

        return Arrays.stream(TopicName.values())
                .flatMap(topicName -> Arrays.stream(ContentType.values())
                        .map(contentType -> toPoolStatus(topicName, contentType, counts)))
                .toList();
    }

    private Map<TopicScope, Long> countQuestionsByTopic() {
        Query query = new Query();
        query.fields().include(QuestionKeys.TOPIC_NAME, QuestionKeys.CONTENT_TYPE);
        List<Question> questions = mongoTemplate.find(query, Question.class);

        return questions.stream()
                .collect(Collectors.groupingBy(
                        question -> new TopicScope(question.getTopicName(), question.getContentType()),
                        Collectors.counting()));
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