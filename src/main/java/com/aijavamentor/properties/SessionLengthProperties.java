package com.aijavamentor.properties;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.SessionLength;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.Map;

/**
 * Количество вопросов на сессию по длине и типу контента.
 * Вынесено из enum {@link SessionLength} в конфиг для тюнинга без передеплоя.
 */
@Validated
@ConfigurationProperties(prefix = "app.session-length")
public record SessionLengthProperties(
        @NotNull Map<SessionLength, @Valid MaxQuestions> limits
) {

    public record MaxQuestions(
            @Positive int theory,
            @Positive int codeReview
    ) {
    }

    public int maxQuestions(SessionLength length, ContentType contentType) {
        MaxQuestions max = limits.get(length);
        return switch (contentType) {
            case THEORY -> max.theory();
            case CODE_REVIEW -> max.codeReview();
        };
    }
}