package com.aijavamentor.security;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.constants.CacheKeys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TokenBlacklistService IT - отзыв токенов в реальном Redis")
class TokenBlacklistServiceIT extends BaseIntegrationTest {

    private static final String OWNER = "owner-1";
    private static final String OTHER_OWNER = "owner-2";

    @Autowired
    private TokenBlacklistService tokenBlacklistService;

    @Autowired
    private RedissonClient redissonClient;

    @Test
    @DisplayName("blacklist - помечает владельца отозванным")
    void blacklist_shouldMarkOwnerBlacklisted() {
        // when
        tokenBlacklistService.blacklist(OWNER);

        // then
        assertThat(tokenBlacklistService.isBlacklisted(OWNER)).isTrue();
    }

    @Test
    @DisplayName("isBlacklisted - отзыв не затрагивает других владельцев")
    void isBlacklisted_shouldBeScopedToOwner() {
        // when
        tokenBlacklistService.blacklist(OWNER);

        // then
        assertThat(tokenBlacklistService.isBlacklisted(OTHER_OWNER)).isFalse();
    }

    @Test
    @DisplayName("clear - снимает отзыв владельца")
    void clear_shouldRemoveBlacklist() {
        // given
        tokenBlacklistService.blacklist(OWNER);

        // when
        tokenBlacklistService.clear(OWNER);

        // then
        assertThat(tokenBlacklistService.isBlacklisted(OWNER)).isFalse();
    }

    @Test
    @DisplayName("blacklist - запись имеет TTL")
    void blacklist_shouldSetTtl() {
        // when
        tokenBlacklistService.blacklist(OWNER);

        // then
        long ttlMs = redissonClient.getBucket(CacheKeys.jwtBlacklist(OWNER)).remainTimeToLive();
        assertThat(ttlMs).isGreaterThan(0);
    }
}
