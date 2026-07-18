package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.ContentType;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Вопрос сессии")
public record QuestionResponse(
        @Schema(description = "Id вопроса")
        String questionId,

        @Schema(description = "Текст вопроса")
        String content,

        @Schema(description = "Тип контента")
        ContentType contentType,

        @Schema(description = "Эталонный ответ; заполнен только для FLASHCARD, иначе null")
        String referenceAnswer
) {
}
