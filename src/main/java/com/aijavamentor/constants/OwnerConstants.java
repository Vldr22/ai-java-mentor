package com.aijavamentor.constants;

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
}
