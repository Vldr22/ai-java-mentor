package com.aijavamentor.dto.request;

import com.aijavamentor.constants.SecurityConstants;
import com.aijavamentor.constants.ValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Запрос на создание ключа доступа")
public record CreateAccessKeyRequest(
        @Schema(description = "Для кого выдан ключ", example = "Иван Иванов, тестовый доступ")
        @NotBlank(message = ValidationMessages.DESCRIPTION_REQUIRED)
        @Size(max = SecurityConstants.ACCESS_KEY_DESCRIPTION_MAX_LENGTH,
                message = ValidationMessages.DESCRIPTION_TOO_LONG)
        String description
) {
}