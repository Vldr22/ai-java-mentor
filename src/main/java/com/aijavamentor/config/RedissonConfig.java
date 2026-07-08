package com.aijavamentor.config;

import com.aijavamentor.domain.Question;
import com.aijavamentor.properties.RateLimitProperties;
import com.aijavamentor.properties.RedisProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bucket4j.distributed.ExpirationAfterWriteStrategy;
import io.github.bucket4j.distributed.proxy.ClientSideConfig;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import io.github.bucket4j.redis.redisson.cas.RedissonBasedProxyManager;
import lombok.RequiredArgsConstructor;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.redisson.codec.TypedJsonJacksonCodec;
import org.redisson.config.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Конфигурация Redisson клиента и зависимой от него инфраструктуры.
 * Глобально StringCodec (читаемые строки); для объектов Question — отдельный JSON-codec.
 */
@Configuration
@RequiredArgsConstructor
public class RedissonConfig {

    private static final String REDIS_URL_FORMAT = "redis://%s:%d";

    private final RedisProperties redisProperties;
    private final RateLimitProperties rateLimitProperties;

    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        config.useSingleServer()
                .setAddress(String.format(REDIS_URL_FORMAT,
                        redisProperties.host(),
                        redisProperties.port()))
                .setPassword(redisProperties.password())
                .setConnectionPoolSize(5)
                .setConnectionMinimumIdleSize(1);
        config.setCodec(new StringCodec());
        return Redisson.create(config);
    }

    /**
     * JSON-codec для бакетов с Question — переиспользует общий ObjectMapper,
     * чтобы формат (даты и пр.) совпадал с остальной сериализацией приложения.
     */
    @Bean
    public TypedJsonJacksonCodec questionCodec(ObjectMapper objectMapper) {
        return new TypedJsonJacksonCodec(Question.class, objectMapper);
    }

    /**
     * Бэкенд для распределённых bucket4j-бакетов (rate-limit по IP). TTL ключа растёт вместе
     * с временем полного восстановления бакета — протухшие/неактивные IP не копятся в Redis вечно.
     */
    @Bean
    public ProxyManager<String> rateLimitProxyManager(RedissonClient redissonClient) {
        Redisson redisson = (Redisson) redissonClient;

        ClientSideConfig clientSideConfig = ClientSideConfig.getDefault()
                .withExpirationAfterWriteStrategy(ExpirationAfterWriteStrategy
                        .basedOnTimeForRefillingBucketUpToMax(rateLimitProperties.refillDuration()));

        return RedissonBasedProxyManager.builderFor(redisson.getCommandExecutor())
                .withClientSideConfig(clientSideConfig)
                .build();
    }
}

