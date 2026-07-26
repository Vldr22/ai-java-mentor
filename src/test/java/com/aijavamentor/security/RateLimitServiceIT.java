package com.aijavamentor.security;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.properties.LoginRateLimitProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RateLimitService IT - лимиты на реальном Redis (bucket4j)")
class RateLimitServiceIT extends BaseIntegrationTest {

    // RFC 5737 - диапазоны
    private static final String IP = "192.0.2.1";
    private static final String OTHER_IP = "192.0.2.2";

    @Autowired
    private RateLimitService rateLimitService;

    @Autowired
    private LoginRateLimitProperties loginRateLimitProperties;

    @Test
    @DisplayName("tryConsumeLogin - пропускает в пределах лимита и блокирует сверх")
    void tryConsumeLogin_shouldBlockAfterCapacity() {
        // given
        int capacity = loginRateLimitProperties.capacity();

        // when & then
        for (int i = 0; i < capacity; i++) {
            assertThat(rateLimitService.tryConsumeLogin(IP)).isTrue();
        }
        assertThat(rateLimitService.tryConsumeLogin(IP)).isFalse();
    }

    @Test
    @DisplayName("tryConsumeLogin - лимит отдельный на каждый IP")
    void tryConsumeLogin_shouldBeScopedToIp() {
        // given
        exhaustLogin(IP);

        // when & then
        assertThat(rateLimitService.tryConsumeLogin(IP)).isFalse();
        assertThat(rateLimitService.tryConsumeLogin(OTHER_IP)).isTrue();
    }

    @Test
    @DisplayName("исчерпание лимита входа не блокирует общий трафик - бакеты независимы")
    void loginAndGeneral_shouldBeIndependentBuckets() {
        // given
        exhaustLogin(IP);

        // when & then
        assertThat(rateLimitService.tryConsumeLogin(IP)).isFalse();
        assertThat(rateLimitService.tryConsume(IP)).isTrue();
    }

    private void exhaustLogin(String ip) {
        for (int i = 0; i < loginRateLimitProperties.capacity(); i++) {
            rateLimitService.tryConsumeLogin(ip);
        }
    }
}
