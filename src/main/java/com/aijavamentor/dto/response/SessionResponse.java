package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.SessionStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Состояние сессии обучения")
public record SessionResponse(
        @Schema(description = "Id сессии")
        String sessionId,

        @Schema(description = "Тема")
        String topicName,

        @Schema(description = "Режим обучения")
        LearningMode mode,

        @Schema(description = "Длина сессии")
        SessionLength sessionLength,

        @Schema(description = "Состояние жизненного цикла сессии")
        SessionStatus status,

        @Schema(description = "Сколько вопросов уже отвечено")
        int totalQuestions,

        @Schema(description = "Средний балл; null пока сессия не завершена")
        Double averageScore
) {
}
