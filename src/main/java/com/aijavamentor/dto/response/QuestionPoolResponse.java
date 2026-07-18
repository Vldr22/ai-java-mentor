package com.aijavamentor.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Вопрос пула в админском просмотре")
public record QuestionPoolResponse(
        @Schema(description = "Id вопроса")
        String id,

        @Schema(description = "Текст вопроса")
        String content,

        @Schema(description = "Сколько раз вопрос выдавался в сессиях")
        int usedCount,

        @Schema(description = "Лучший балл, полученный на этом вопросе")
        int bestScore,

        @Schema(description = "Дата создания")
        LocalDateTime createdAt
) {
}
