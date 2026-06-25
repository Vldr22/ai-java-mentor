package com.aijavamentor.security;

import com.aijavamentor.constants.SecurityConstants;
import lombok.experimental.UtilityClass;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Генерация сырого ключа доступа: префикс + случайные байты (base64url).
 * Сырой ключ показывается владельцу один раз, в БД хранится только его хэш ({@link KeyHasher}).
 */
@UtilityClass
public class AccessKeyGenerator {

    private final SecureRandom RANDOM = new SecureRandom();
    private final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();

    public String generate() {
        byte[] bytes = new byte[SecurityConstants.ACCESS_KEY_BYTES];
        RANDOM.nextBytes(bytes);
        return SecurityConstants.ACCESS_KEY_PREFIX + ENCODER.encodeToString(bytes);
    }
}