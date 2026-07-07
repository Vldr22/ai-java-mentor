package com.aijavamentor.domain.enums;

import com.aijavamentor.constants.ErrorMessages;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/**
 * Тип блока объяснения в AI-фидбеке: обычный текст или блок кода.
 * Значение enum ({@code value}) - представление на проводе, отдельное от имени константы.
 */
@Getter
@RequiredArgsConstructor
public enum ExplanationType {

    TEXT("text"),
    CODE("code");

    @JsonValue
    private final String value;

    @JsonCreator
    public static ExplanationType fromValue(String value) {
        return Arrays.stream(values())
                .filter(type -> type.value.equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(ErrorMessages.UNKNOWN_EXPLANATION_TYPE + value));
    }
}