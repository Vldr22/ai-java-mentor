package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.UserRole;

public record OwnerResponse(
        String ownerId,
        UserRole role
) {
}