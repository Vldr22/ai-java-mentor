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
 * Конфигурация AI клиента.
 */
@Slf4j
@Configuration
public class AiClientConfig {

    /**
     * Исполнитель для асинхронного стриминга ответов AI — по одному виртуальному
     * потоку на запрос, в соответствии с {@code spring.threads.virtual.enabled}.
     */
    @Bean
    public ExecutorService aiStreamingExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }

    /**
     * Выбирает реализацию на основе app.ai.provider.
     */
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