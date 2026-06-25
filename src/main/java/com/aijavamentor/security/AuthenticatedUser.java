package com.aijavamentor.security;

import com.aijavamentor.domain.enums.UserRole;

/**
 * Аутентифицированный владелец запроса: идентификатор и роль. Лежит в SecurityContext.
 */
public record AuthenticatedUser(
        String ownerId,
        UserRole role
) {
}