package com.aijavamentor.security;

import com.aijavamentor.constants.CacheKeys;
import com.aijavamentor.properties.SecurityProperties;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

/**
 * Мгновенный отзыв токенов по {@code ownerId}. TTL записи в Redis = TTL токена.
 */
@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private final RedissonClient redissonClient;
    private final SecurityProperties securityProperties;

    public void blacklist(String ownerId) {
        RBucket<Boolean> bucket = redissonClient.getBucket(CacheKeys.jwtBlacklist(ownerId));
        bucket.set(true, securityProperties.jwt().ttl());
    }

    public void clear(String ownerId) {
        redissonClient.getBucket(CacheKeys.jwtBlacklist(ownerId)).delete();
    }

    public boolean isBlacklisted(String ownerId) {
        return redissonClient.getBucket(CacheKeys.jwtBlacklist(ownerId)).isExists();
    }
}