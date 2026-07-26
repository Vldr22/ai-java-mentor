package com.aijavamentor;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.test.context.ActiveProfiles;

/**
 * Базовый класс интеграционных тестов: поднимает контекст на профиле {@code test}
 * с контейнерами MongoDB и Redis. Перед каждым тестом очищает Redis и документы Mongo
 * (коллекции и индексы сохраняются) и сбрасывает circuit breaker'ы - изоляция состояния между тестами.
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
public abstract class BaseIntegrationTest {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @BeforeEach
    void cleanState() {
        redissonClient.getKeys().flushall();
        mongoTemplate.getCollectionNames()
                .forEach(name -> mongoTemplate.remove(new Query(), name));
        circuitBreakerRegistry.getAllCircuitBreakers().forEach(CircuitBreaker::reset);
    }
}
