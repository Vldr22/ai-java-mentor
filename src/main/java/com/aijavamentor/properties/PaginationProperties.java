package com.aijavamentor.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Параметры пагинации: дефолтный и максимальный размер страницы.
 */
@ConfigurationProperties(prefix = "app.pagination")
public record PaginationProperties(
        int defaultPageSize,
        int maxPageSize
) {
}