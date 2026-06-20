package com.aijavamentor.domain.enums;

import lombok.Getter;

/**
 * Режим обучения. Несёт свой {@link ContentType}.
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
