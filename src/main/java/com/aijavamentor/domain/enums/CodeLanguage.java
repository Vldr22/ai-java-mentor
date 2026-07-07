package com.aijavamentor.domain.enums;

import com.aijavamentor.constants.ErrorMessages;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/**
 * Язык code-блока в AI-фидбеке. Заполняется только для блоков типа
 * {@link ExplanationType#CODE}. Значение enum ({@code value}) - представление на проводе.
 */
@Getter
@RequiredArgsConstructor
public enum CodeLanguage {

    JAVA("java"),
    SQL("sql"),
    JSON("json"),
    BASH("bash"),
    YAML("yaml"),
    PROPERTIES("properties");

    @JsonValue
    private final String value;

    @JsonCreator
    public static CodeLanguage fromValue(String value) {
        return Arrays.stream(values())
                .filter(language -> language.value.equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(ErrorMessages.UNKNOWN_CODE_LANGUAGE + value));
    }
}