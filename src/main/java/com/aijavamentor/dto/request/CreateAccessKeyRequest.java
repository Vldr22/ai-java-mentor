package com.aijavamentor.dto.request;

import com.aijavamentor.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Запрос на создание ключа доступа")
public record CreateAccessKeyRequest(
        @Schema(description = "Для кого выдан ключ", example = "Иван Иванов, тестовый доступ")
        @NotBlank(message = ValidationMessages.DESCRIPTION_REQUIRED)
        String description
) {
}