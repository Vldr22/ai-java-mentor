package com.aijavamentor.config;

import com.aijavamentor.properties.RedisProperties;
import lombok.RequiredArgsConstructor;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.redisson.config.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Конфигурация Redisson клиента.
 * Использует StringCodec для хранения данных в читаемом формате.
 */
@Configuration
@RequiredArgsConstructor
public class RedissonConfig {

    private static final String REDIS_URL_FORMAT = "redis://%s:%d";

    private final RedisProperties redisProperties;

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
}


