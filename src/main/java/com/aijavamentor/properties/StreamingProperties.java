package com.aijavamentor.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Настройки стримингового фидбека.
 */
@ConfigurationProperties(prefix = "app.streaming")
public record StreamingProperties(
        long sseTimeoutMs
) {}
