package com.aijavamentor.config;

import com.aijavamentor.client.AiClient;
import com.aijavamentor.client.AnthropicAiClient;
import com.aijavamentor.client.AnthropicMessageFactory;
import com.aijavamentor.client.AnthropicQuestionsReader;
import com.aijavamentor.client.AnthropicToolFactory;
import com.aijavamentor.prompt.PromptProvider;
import com.aijavamentor.properties.AiProperties;
import com.aijavamentor.properties.AiProperties.AnthropicProperties;
import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Бины AI-слоя: {@link AiClient} (реализация по app.ai.provider) и executor
 * стримингового фидбека — по виртуальному потоку на запрос.
 */
@Slf4j
@Configuration
public class AiClientConfig {

    @Bean
    public ExecutorService aiStreamingExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }

    @Bean
    public AiClient aiClient(AiProperties aiProperties, PromptProvider promptProvider,
                             ExecutorService aiStreamingExecutor) {
        log.debug("Creating AI client for provider: {}", aiProperties.provider());
        return switch (aiProperties.provider()) {
            case ANTHROPIC -> anthropicAiClient(
                    aiProperties.anthropic(), promptProvider, aiStreamingExecutor);
        };
    }

    private AiClient anthropicAiClient(AnthropicProperties props, PromptProvider promptProvider,
                                       ExecutorService executor) {
        AnthropicClient sdk = AnthropicOkHttpClient.builder()
                .apiKey(props.apiKey())
                .build();

        AnthropicToolFactory toolFactory = new AnthropicToolFactory();

        AnthropicMessageFactory messageFactory = new AnthropicMessageFactory(
                props.model(), props.maxTokens(), toolFactory);

        AnthropicQuestionsReader questionsReader = new AnthropicQuestionsReader();

        return new AnthropicAiClient(sdk, messageFactory, questionsReader, promptProvider, executor);
    }
}