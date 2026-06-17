package com.aijavamentor.domain.enums;

import lombok.Getter;

/**
 * Режим обучения. Несёт свой тип контента ({@link ContentType}) — это фиксированный
 * доменный факт, единый источник маппинга mode -> contentType.
 * QUIZ и FLASHCARD делят общий THEORY-пул, CODE_REVIEW — свой.
 */
@Getter
public enum LearningMode {

    QUIZ(ContentType.THEORY),
    FLASHCARD(ContentType.THEORY),
    CODE_REVIEW(ContentType.CODE_REVIEW);

    private final ContentType contentType;

    LearningMode(ContentType contentType) {
        this.contentType = contentType;
    }

}
