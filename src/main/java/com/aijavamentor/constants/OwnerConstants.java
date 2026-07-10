package com.aijavamentor.constants;

import com.aijavamentor.domain.enums.UserRole;
import lombok.experimental.UtilityClass;

import java.util.UUID;

/**
 * Идентификаторы владельцев данных для ролей без персонального ключа.
 */
@UtilityClass
public class OwnerConstants {

    public final String ADMIN = "ADMIN";
    public final String GUEST_PREFIX = "guest-";

    /**
     * Уникальный ownerId анонимного гостя - у каждого визитёра своя изолированная область данных.
     */
    public String guestOwnerId() {
        return GUEST_PREFIX + UUID.randomUUID();
    }

    /**
     * Роль владельца по форме его id: служебный ADMIN-id, гостевой префикс - DEMO, иначе USER (id ключа).
     */
    public UserRole roleOf(String ownerId) {
        if (ADMIN.equals(ownerId)) {
            return UserRole.ADMIN;
        }

        if (ownerId.startsWith(GUEST_PREFIX)) {
            return UserRole.DEMO;
        }

        return UserRole.USER;
    }
}
