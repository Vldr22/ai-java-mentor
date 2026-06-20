package com.aijavamentor.config;

import com.aijavamentor.ai_client.AiClient;
import com.aijavamentor.ai_client.AnthropicAiClient;
import com.aijavamentor.ai_client.PromptLoader;
import com.aijavamentor.ai_client.PromptResolver;
import com.aijavamentor.properties.AiProperties;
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
    public AiClient aiClient(AiProperties aiProperties, PromptLoader promptLoader,
                             PromptResolver promptResolver, ExecutorService aiStreamingExecutor) {
        log.debug("Creating AI client for provider: {}", aiProperties.provider());
        return switch (aiProperties.provider()) {
            case ANTHROPIC -> new AnthropicAiClient(aiProperties, promptLoader, promptResolver, aiStreamingExecutor);
            // TODO: case OPENROUTER -> new OpenRouterAiClient(aiProperties, promptLoader, promptResolver, aiStreamingExecutor);
        };
    }
}