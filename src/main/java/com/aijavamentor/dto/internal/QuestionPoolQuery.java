package com.aijavamentor.dto.internal;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.QuestionSortBy;
import com.aijavamentor.domain.enums.TopicName;
import org.springframework.data.domain.Sort;

/**
 * Параметры просмотра пула вопросов темы: фильтры, сортировка и пагинация.
 */
public record QuestionPoolQuery(
        TopicName topicName,
        ContentType contentType,
        String search,
        QuestionSortBy sortBy,
        Sort.Direction direction,
        Integer page,
        Integer size
) {
}