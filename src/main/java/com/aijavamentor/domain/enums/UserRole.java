package com.aijavamentor.domain.enums;

import com.aijavamentor.constants.SecurityConstants;

/**
 * Роль пользователя, определяющая уровень доступа к API.
 */
public enum UserRole {
    DEMO,
    USER,
    ADMIN;

    public String getAuthority() {
        return SecurityConstants.ROLE_PREFIX + name();
    }

}
