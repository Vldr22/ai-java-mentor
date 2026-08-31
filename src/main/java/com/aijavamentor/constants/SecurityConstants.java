package com.aijavamentor.constants;

import lombok.experimental.UtilityClass;

/**
 * Константы для слоя безопасности
 */
@UtilityClass
public class SecurityConstants {

    public final String ROLE_PREFIX = "ROLE_";
    public final String ROLE_CLAIM = "role";
    public final int MIN_KEY_BYTES = 32;

    public final String ACCESS_KEY_PREFIX = "ajm_";
    public final int ACCESS_KEY_BYTES = 32;
    public final int ACCESS_KEY_DESCRIPTION_MAX_LENGTH = 100;

    public final String COOKIE_NAME = "ACCESS_TOKEN";
    public final String COOKIE_SAME_SITE = "Strict";
}
