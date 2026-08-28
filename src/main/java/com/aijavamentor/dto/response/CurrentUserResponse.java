package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Текущий владелец запроса. JWT передаётся в cookie")
public record CurrentUserResponse(
        @Schema(description = "Роль владельца")
        UserRole role
) {
}
