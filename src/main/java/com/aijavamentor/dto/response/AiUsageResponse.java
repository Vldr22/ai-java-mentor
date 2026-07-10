package com.aijavamentor.dto.response;

import java.math.BigDecimal;

public record AiUsageResponse(
        String date,
        long inputTokens,
        long outputTokens,
        long cacheCreationTokens,
        long cacheReadTokens,
        BigDecimal costCents,
        int requestCount
) {
}
