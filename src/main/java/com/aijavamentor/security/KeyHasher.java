package com.aijavamentor.security;

import com.aijavamentor.constants.ErrorMessages;
import lombok.experimental.UtilityClass;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Хэширование access-ключей через SHA-256. Один алгоритм и при создании ключа,
 * и при проверке на логине — иначе хэши не совпадут.
 */
@UtilityClass
public class KeyHasher {

    private final String ALGORITHM = "SHA-256";

    public String hash(String rawKey) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            byte[] hash = digest.digest(rawKey.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(ErrorMessages.HASH_ALGORITHM_UNAVAILABLE, e);
        }
    }
}