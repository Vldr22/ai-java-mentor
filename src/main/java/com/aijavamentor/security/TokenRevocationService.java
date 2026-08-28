package com.aijavamentor.security;

import com.aijavamentor.constants.CacheKeys;
import com.aijavamentor.properties.SecurityProperties;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.LongCodec;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Отзыв токенов владельца. Хранится момент отзыва: токен недействителен, если выпущен раньше.
 * Отметка живёт столько же, сколько токен - дальше отзывать уже нечего.
 */
@Service
@RequiredArgsConstructor
public class TokenRevocationService {

    private final RedissonClient redissonClient;
    private final SecurityProperties securityProperties;

    public void revoke(String ownerId) {
        bucket(ownerId).set(Instant.now().getEpochSecond(), securityProperties.jwt().ttl());
    }

    public boolean isRevoked(String ownerId, Instant issuedAt) {
        Long revokedAt = bucket(ownerId).get();

        return revokedAt != null && issuedAt.getEpochSecond() < revokedAt;
    }

    /**
     * Глобальный кодек клиента строковый, поэтому число просят явным кодеком -
     * иначе значение вернётся строкой.
     */
    private RBucket<Long> bucket(String ownerId) {
        return redissonClient.getBucket(CacheKeys.tokenRevocation(ownerId), LongCodec.INSTANCE);
    }
}
