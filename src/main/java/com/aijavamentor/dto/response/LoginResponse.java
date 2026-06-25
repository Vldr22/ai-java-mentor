package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.UserRole;

public record LoginResponse(
        UserRole role
) {
}
