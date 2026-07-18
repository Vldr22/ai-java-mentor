package com.aijavamentor.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Клиентская конфигурация для фронтенда")
public record ClientConfigResponse(
        @Schema(description = "Максимальная длина ответа в символах")
        int maxAnswerLength
) {
}
