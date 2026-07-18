package com.aijavamentor.dto.request;

import com.aijavamentor.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Запрос на вход по ключу доступа")
public record LoginRequest(
        @Schema(description = "Ключ доступа, выдаётся администратором", example = "ajm_<ваш-ключ>")
        @NotBlank(message = ValidationMessages.KEY_REQUIRED)
        String key
) {
}