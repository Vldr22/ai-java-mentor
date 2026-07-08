package com.aijavamentor.properties;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Параметры пагинации: дефолтный и максимальный размер страницы.
 */
@Validated
@ConfigurationProperties(prefix = "app.pagination")
public record PaginationProperties(
        @Positive int defaultPageSize,
        @Positive int maxPageSize
) {
}