package com.aijavamentor.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Длина сессии обучения.
 * Определяет максимальное количество вопросов в сессии.
 */
@Getter
@RequiredArgsConstructor
public enum SessionLength {
    SHORT(5),
    MEDIUM(10),
    LONG(20);

    private final int maxQuestions;
}
