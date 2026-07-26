package com.aijavamentor.client.resilience;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Синхронный гейт доступности AI: при разомкнутой цепи отбивает вызов до старта (в т.ч. до открытия SSE).
 * Учёт исходов - на {@code @CircuitBreaker} в {@link ResilientAiClient}, здесь только проверка состояния.
 */
@Component
@RequiredArgsConstructor
public class AiCircuitBreakerGuard {

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public void enforceAvailability() {
        CircuitBreaker breaker = circuitBreakerRegistry.circuitBreaker(ResilientAiClient.CIRCUIT_BREAKER_NAME);
        CircuitBreaker.State state = breaker.getState();

        if (state == CircuitBreaker.State.OPEN || state == CircuitBreaker.State.FORCED_OPEN) {
            throw CallNotPermittedException.createCallNotPermittedException(breaker);
        }
    }
}
