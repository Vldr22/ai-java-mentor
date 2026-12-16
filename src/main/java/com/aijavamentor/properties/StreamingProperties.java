package com.aijavamentor.properties;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Настройки стримингового фидбека.
 */
@Validated
@ConfigurationProperties(prefix = "app.streaming")
public record StreamingProperties(
        @Positive long sseTimeoutMs
) {
}
