package com.aijavamentor.service;

import com.aijavamentor.constants.QuestionKeys;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.QuestionSortBy;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.internal.QuestionPoolQuery;
import com.aijavamentor.properties.PaginationProperties;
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

import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Просмотр пула вопросов для админки: поиск и сортировка.
 */
@Service
@RequiredArgsConstructor
public class QuestionAdminService {

    private final MongoTemplate mongoTemplate;
    private final PaginationProperties paginationProperties;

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