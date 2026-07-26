package com.aijavamentor.client.resilience;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.client.AiClient;
import com.aijavamentor.client.AiFeedbackRequest;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.exception.AiServiceException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("ResilientAiClient IT - circuit breaker вокруг вызовов провайдера")
class ResilientAiClientIT extends BaseIntegrationTest {

    private static final int FAILURES_TO_OPEN = 5;

    @MockitoBean
    @DelegateAiClient
    private AiClient delegate;

    @Autowired
    private AiClient aiClient;

    @Test
    @DisplayName("generateQuestions - после порога ошибок цепь размыкается и отбивает без вызова делегата")
    void generateQuestions_opensCircuitAndFailsFast() {
        // given
        when(delegate.generateQuestions(any(), any(), anyInt()))
                .thenThrow(AiServiceException.callFailed("test"));

        // when
        for (int i = 0; i < FAILURES_TO_OPEN; i++) {
            assertThatThrownBy(() -> aiClient.generateQuestions(TopicName.OOP.name(), ContentType.THEORY, 5))
                    .isInstanceOf(AiServiceException.class);
        }

        // then
        assertThatThrownBy(() -> aiClient.generateQuestions(TopicName.OOP.name(), ContentType.THEORY, 5))
                .isInstanceOf(CallNotPermittedException.class);
        verify(delegate, times(FAILURES_TO_OPEN)).generateQuestions(any(), any(), anyInt());
    }

    @Test
    @DisplayName("generateFeedbackStream - провалившиеся стримы размыкают цепь, открытая отклоняет вызов")
    void generateFeedbackStream_failedStreamsOpenCircuit() {
        // given
        when(delegate.generateFeedbackStream(any(), any()))
                .thenReturn(CompletableFuture.failedFuture(AiServiceException.streamFailed("test")));
        AiFeedbackRequest request = new AiFeedbackRequest("вопрос", "ответ", ContentType.THEORY);

        // when
        for (int i = 0; i < FAILURES_TO_OPEN; i++) {
            assertThatThrownBy(() -> aiClient.generateFeedbackStream(request, chunk -> { }).join())
                    .isInstanceOf(CompletionException.class);
        }

        // then
        assertThatThrownBy(() -> aiClient.generateFeedbackStream(request, chunk -> { }).join())
                .isInstanceOf(CompletionException.class)
                .hasCauseInstanceOf(CallNotPermittedException.class);
    }
}
