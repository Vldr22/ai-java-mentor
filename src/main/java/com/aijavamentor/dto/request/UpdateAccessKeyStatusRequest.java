package com.aijavamentor.dto.request;

import com.aijavamentor.constants.ValidationMessages;
import com.aijavamentor.domain.enums.AccessKeyStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Запрос на смену статуса ключа доступа")
public record UpdateAccessKeyStatusRequest(
        @Schema(description = "Новый статус ключа", example = "INACTIVE")
        @NotNull(message = ValidationMessages.STATUS_REQUIRED)
        AccessKeyStatus status
) {
}