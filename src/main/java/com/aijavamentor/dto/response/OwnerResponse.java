package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Владелец данных со статистикой")
public record OwnerResponse(
        @Schema(description = "Id владельца: id ключа для USER или гостевой id для DEMO")
        String ownerId,

        @Schema(description = "Роль владельца, выведена из формы id")
        UserRole role
) {
}