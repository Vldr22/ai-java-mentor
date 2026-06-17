package com.aijavamentor.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Настройки валидации пользовательского ввода.
 * Лимит длины ответа — защита от раздувания input-токенов при оценке AI.
 */
@ConfigurationProperties(prefix = "app.validation")
public record ValidationProperties(
        int maxAnswerLength
) {
}
