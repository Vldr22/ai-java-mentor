package com.aijavamentor.security;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.constants.CacheKeys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TokenRevocationService IT - отзыв токенов в реальном Redis")
class TokenRevocationServiceIT extends BaseIntegrationTest {

    private static final String OWNER = "owner-1";
    private static final String OTHER_OWNER = "owner-2";
    private static final int ONE_MINUTE_SECONDS = 60;

    @Autowired
    private TokenRevocationService tokenRevocationService;

    @Autowired
    private RedissonClient redissonClient;

    @Test
    @DisplayName("revoke - токен, выпущенный до отзыва, недействителен")
    void revoke_shouldRejectOlderToken() {
        // given
        Instant issuedBefore = Instant.now().minusSeconds(ONE_MINUTE_SECONDS);

        // when
        tokenRevocationService.revoke(OWNER);

        // then
        assertThat(tokenRevocationService.isRevoked(OWNER, issuedBefore)).isTrue();
    }

    @Test
    @DisplayName("revoke - токен, выпущенный после отзыва, действителен: повторный вход работает")
    void revoke_shouldAllowNewerToken() {
        // given
        Instant issuedAfter = Instant.now().plusSeconds(ONE_MINUTE_SECONDS);

        // when
        tokenRevocationService.revoke(OWNER);

        // then
        assertThat(tokenRevocationService.isRevoked(OWNER, issuedAfter)).isFalse();
    }

    @Test
    @DisplayName("isRevoked - отзыв не затрагивает других владельцев")
    void isRevoked_shouldBeScopedToOwner() {
        // given
        Instant issuedBefore = Instant.now().minusSeconds(ONE_MINUTE_SECONDS);

        // when
        tokenRevocationService.revoke(OWNER);

        // then
        assertThat(tokenRevocationService.isRevoked(OTHER_OWNER, issuedBefore)).isFalse();
    }

    @Test
    @DisplayName("revoke - отметка имеет TTL")
    void revoke_shouldSetTtl() {
        // when
        tokenRevocationService.revoke(OWNER);

        // then
        long ttlMs = redissonClient.getBucket(CacheKeys.tokenRevocation(OWNER)).remainTimeToLive();
        assertThat(ttlMs).isGreaterThan(0);
    }
}
