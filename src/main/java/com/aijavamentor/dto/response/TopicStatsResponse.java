package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.ContentType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Статистика владельца по теме")
public record TopicStatsResponse(
        @Schema(description = "Тема")
        String topicName,

        @Schema(description = "Тип контента")
        ContentType contentType,

        @Schema(description = "Количество завершённых сессий")
        int totalSessions,

        @Schema(description = "Суммарно отвечено вопросов")
        int totalQuestions,

        @Schema(description = "Средний балл по шкале 0-10")
        Double averageScore,

        @Schema(description = "Когда последний раз практиковались по теме")
        LocalDateTime lastPracticedAt
) {
}
