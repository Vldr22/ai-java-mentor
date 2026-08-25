package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.SessionLength;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Количество вопросов для длины сессии и типа контента")
public record SessionLimitResponse(

        @Schema(description = "Длина сессии")
        SessionLength length,

        @Schema(description = "Тип контента")
        ContentType contentType,

        @Schema(description = "Количество вопросов в сессии")
        int maxQuestions
) {
}
