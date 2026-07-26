package com.aijavamentor.client.resilience;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("AiCircuitBreakerGuard - синхронный гейт по состоянию цепи")
class AiCircuitBreakerGuardTest {

    private CircuitBreakerRegistry registry;
    private AiCircuitBreakerGuard guard;

    @BeforeEach
    void setUp() {
        registry = CircuitBreakerRegistry.ofDefaults();
        guard = new AiCircuitBreakerGuard(registry);
    }

    @Test
    @DisplayName("enforceAvailability - при закрытой цепи проходит без исключения")
    void enforceAvailability_closed_passes() {
        // when & then
        assertThatNoException().isThrownBy(() -> guard.enforceAvailability());
    }

    @Test
    @DisplayName("enforceAvailability - при разомкнутой цепи бросает CallNotPermittedException")
    void enforceAvailability_open_throws() {
        // given
        registry.circuitBreaker(ResilientAiClient.CIRCUIT_BREAKER_NAME).transitionToOpenState();

        // when & then
        assertThatThrownBy(() -> guard.enforceAvailability())
                .isInstanceOf(CallNotPermittedException.class);
    }
}
