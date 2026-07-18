package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Наполнение пула по паре тема и тип контента")
public record QuestionPoolStatusResponse(
        @Schema(description = "Тема")
        TopicName topicName,

        @Schema(description = "Тип контента")
        ContentType contentType,

        @Schema(description = "Сколько вопросов накоплено")
        int count,

        @Schema(description = "Лимит вопросов по конфигу")
        int limit
) {
}
