package com.aijavamentor.dto.response;

import java.time.LocalDateTime;

public record QuestionPoolResponse(
        String id,
        String content,
        int usedCount,
        int bestScore,
        LocalDateTime createdAt
) {
}