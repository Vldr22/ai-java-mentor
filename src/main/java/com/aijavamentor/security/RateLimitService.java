package com.aijavamentor.security;

import com.aijavamentor.constants.CacheKeys;
import com.aijavamentor.properties.LoginRateLimitProperties;
import com.aijavamentor.properties.RateLimitProperties;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.distributed.BucketProxy;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * Rate-limit на распределённых bucket4j-бакетах (Redisson-бэкенд).
 * Общий трафик и попытки входа считаются в независимых бакетах с разными лимитами -
 * исчерпание общего лимита не должно блокировать возможность залогиниться.
 */
@Service
@RequiredArgsConstructor
public class RateLimitService {

    private final ProxyManager<String> proxyManager;
    private final RateLimitProperties rateLimitProperties;
    private final LoginRateLimitProperties loginRateLimitProperties;

    /**
     * Пытается списать один токен бакета анонимного гостя по IP.
     *
     * @return true, если запрос укладывается в лимит
     */
    public boolean tryConsume(String ip) {
        return bucket(CacheKeys.rateLimitIp(ip), rateLimitProperties.capacity(),
                rateLimitProperties.refillDuration())
                .tryConsume(1);
    }

    /**
     * Пытается списать один токен бакета попыток входа по IP - защита от перебора ключей доступа.
     *
     * @return true, если запрос укладывается в лимит
     */
    public boolean tryConsumeLogin(String ip) {
        return bucket(CacheKeys.rateLimitLogin(ip), loginRateLimitProperties.capacity(),
                loginRateLimitProperties.refillDuration())
                .tryConsume(1);
    }

    private BucketProxy bucket(String key, int capacity, Duration refillDuration) {
        return proxyManager.builder().build(key, bucketConfigurationSupplier(capacity, refillDuration));
    }

    private Supplier<BucketConfiguration> bucketConfigurationSupplier(int capacity, Duration refillDuration) {
        return () -> BucketConfiguration.builder()
                .addLimit(Bandwidth.builder()
                        .capacity(capacity)
                        .refillGreedy(capacity, refillDuration)
                        .build())
                .build();
    }
}