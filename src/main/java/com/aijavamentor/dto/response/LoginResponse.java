package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Результат входа. JWT возвращается в cookie")
public record LoginResponse(
        @Schema(description = "Роль вошедшего владельца")
        UserRole role
) {
}
