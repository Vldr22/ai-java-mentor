package com.aijavamentor.properties;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Ограничение частоты попыток входа ({@code /auth/login}) по IP - отдельный.
 */
@Validated
@ConfigurationProperties(prefix = "app.rate-limit-login")
public record LoginRateLimitProperties(
        @Positive int capacity,
        @NotNull @DurationMin(seconds = 1) Duration refillDuration
) {
}