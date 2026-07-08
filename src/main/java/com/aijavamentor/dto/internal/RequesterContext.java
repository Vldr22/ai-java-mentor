package com.aijavamentor.dto.internal;

import com.aijavamentor.domain.enums.UserRole;

/**
 * Инициатор запроса: владелец и роль.
 */
public record RequesterContext(
        String ownerId,
        UserRole role
) {
}