package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

@Schema(description = "Ограничения демо-доступа")
public record DemoLimitsResponse(
        @Schema(description = "Единственная доступная длина сессии")
        SessionLength sessionLength,

        @Schema(description = "Сколько сессий доступно в каждом режиме")
        int maxSessionsPerMode,

        @Schema(description = "Предел отвеченных вопросов по режимам; режимы без AI-оценки не ограничены")
        Map<LearningMode, Integer> maxQuestions
) {
}
