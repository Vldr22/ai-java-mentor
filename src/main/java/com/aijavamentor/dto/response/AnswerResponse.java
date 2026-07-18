package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.SelfEvaluation;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Результат сохранённого ответа")
public record AnswerResponse(
        @Schema(description = "Id ответа")
        String answerId,

        @Schema(description = "Балл за ответ по шкале 0-10")
        Integer score,

        @Schema(description = "AI-оценка; null для FLASHCARD")
        AiFeedbackResponse aiFeedback,

        @Schema(description = "Самооценка; заполнена только для FLASHCARD")
        SelfEvaluation selfEvaluation,

        @Schema(description = "Завершена ли сессия этим ответом")
        boolean sessionCompleted
) {
}
