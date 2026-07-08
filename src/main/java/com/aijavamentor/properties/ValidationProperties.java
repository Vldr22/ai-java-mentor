package com.aijavamentor.properties;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Настройки валидации пользовательского ввода.
 * Лимит длины ответа — защита от раздувания input-токенов при оценке AI.
 */
@Validated
@ConfigurationProperties(prefix = "app.validation")
public record ValidationProperties(
        @Positive int maxAnswerLength
) {
}
