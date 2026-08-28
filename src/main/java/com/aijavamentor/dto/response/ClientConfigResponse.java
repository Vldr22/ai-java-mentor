package com.aijavamentor.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Клиентская конфигурация для фронтенда")
public record ClientConfigResponse(
        @Schema(description = "Максимальная длина ответа в символах")
        int maxAnswerLength,

        @Schema(description = "Количество вопросов на сессию по длине сессии и типу контента")
        List<SessionLimitResponse> sessionLimits,

        @Schema(description = "Ограничения демо-доступа")
        DemoLimitsResponse demoLimits
) {
}
