package com.aijavamentor.domain.enums;

import lombok.RequiredArgsConstructor;

/**
 * Длина сессии обучения.
 * Количество вопросов зависит от типа контента — код-ревью занимает больше времени,
 * поэтому сессии короче по количеству задач.
 */
@RequiredArgsConstructor
public enum SessionLength {
    SHORT(5, 3),
    MEDIUM(10, 5),
    LONG(20, 8);

    private final int theoryMaxQuestions;
    private final int codeReviewMaxQuestions;

    public int getMaxQuestions(ContentType contentType) {
        return switch (contentType) {
            case THEORY -> theoryMaxQuestions;
            case CODE_REVIEW -> codeReviewMaxQuestions;
        };
    }
}
