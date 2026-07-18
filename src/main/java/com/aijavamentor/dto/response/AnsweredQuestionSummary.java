package com.aijavamentor.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Сводка по отвеченному вопросу в итогах сессии")
public record AnsweredQuestionSummary(
        @Schema(description = "Id вопроса")
        String questionId,

        @Schema(description = "Текст вопроса")
        String questionContent,

        @Schema(description = "Балл за ответ по шкале 0-10")
        int score
) {
}
