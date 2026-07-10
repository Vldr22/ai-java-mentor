package com.aijavamentor.domain.enums;

import com.aijavamentor.constants.QuestionKeys;
import lombok.Getter;

/**
 * Поле сортировки пула вопросов в админке.
 */
@Getter
public enum QuestionSortBy {

    USED_COUNT(QuestionKeys.USED_COUNT),
    BEST_SCORE(QuestionKeys.BEST_SCORE),
    CREATED_AT(QuestionKeys.CREATED_AT);

    private final String fieldName;

    QuestionSortBy(String fieldName) {
        this.fieldName = fieldName;
    }
}