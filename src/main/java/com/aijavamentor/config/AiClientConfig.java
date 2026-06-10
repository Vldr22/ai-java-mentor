package com.aijavamentor.config;

import com.aijavamentor.ai_client.AiClient;
import com.aijavamentor.ai_client.AnthropicAiClient;
import com.aijavamentor.ai_client.PromptLoader;
import com.aijavamentor.ai_client.PromptResolver;
import com.aijavamentor.properties.AiProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Конфигурация AI клиента.
 * Выбирает реализацию на основе app.ai.provider.
 */
@Slf4j
@Configuration
public class AiClientConfig {

    @Bean
    public AiClient aiClient(AiProperties aiProperties, PromptLoader promptLoader,
                             PromptResolver promptResolver) {
        log.debug("Creating AI client for provider: {}", aiProperties.provider());
        return switch (aiProperties.provider()) {
            case ANTHROPIC -> new AnthropicAiClient(aiProperties, promptLoader, promptResolver);
            // TODO: case OPENROUTER -> new OpenRouterAiClient(aiProperties, promptLoader, promptResolver);
        };
    }
}