package com.aijavamentor.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Расход на AI за один день")
public record AiUsageResponse(
        @Schema(description = "Дата в формате ISO yyyy-MM-dd", example = "2026-07-11")
        String date,

        @Schema(description = "Входные токены")
        long inputTokens,

        @Schema(description = "Выходные токены")
        long outputTokens,

        @Schema(description = "Токены на создание кэша промпта")
        long cacheCreationTokens,

        @Schema(description = "Токены на чтение из кэша промпта")
        long cacheReadTokens,

        @Schema(description = "Стоимость за день в центах")
        BigDecimal costCents,

        @Schema(description = "Количество запросов к AI")
        int requestCount
) {
}
