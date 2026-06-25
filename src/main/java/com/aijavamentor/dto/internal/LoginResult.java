package com.aijavamentor.dto.internal;

import com.aijavamentor.domain.enums.UserRole;

/**
 * Результат входа: токен для cookie и роль для тела ответа.
 */
public record LoginResult(
        String token,
        UserRole role
) {
}
