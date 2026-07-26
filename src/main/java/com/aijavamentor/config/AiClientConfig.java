package com.aijavamentor.config;

import com.aijavamentor.client.AiClient;
import com.aijavamentor.client.AiUsageTracker;
import com.aijavamentor.client.anthropic.AnthropicAiClient;
import com.aijavamentor.client.anthropic.AnthropicMessageFactory;
import com.aijavamentor.client.anthropic.AnthropicQuestionsReader;
import com.aijavamentor.client.anthropic.AnthropicToolFactory;
import com.aijavamentor.client.resilience.DelegateAiClient;
import com.aijavamentor.constants.ErrorMessages;
import com.aijavamentor.domain.enums.AnthropicModel;
import com.aijavamentor.prompt.PromptProvider;
import com.aijavamentor.properties.AiPricingProperties;
import com.aijavamentor.properties.AiProperties;
import com.aijavamentor.properties.AiProperties.AnthropicProperties;
import com.aijavamentor.service.BudgetService;
import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.core.Timeout;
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
    @DelegateAiClient
    public AiClient aiClient(AiProperties aiProperties, PromptProvider promptProvider,
                             ExecutorService aiStreamingExecutor, BudgetService budgetService,
                             AiPricingProperties aiPricingProperties) {
        log.debug("Creating AI client for provider: {}", aiProperties.provider());
        return switch (aiProperties.provider()) {
            case ANTHROPIC -> anthropicAiClient(
                    aiProperties.anthropic(), promptProvider, aiStreamingExecutor, budgetService, aiPricingProperties);
        };
    }

    private AiClient anthropicAiClient(AnthropicProperties props, PromptProvider promptProvider,
                                       ExecutorService executor, BudgetService budgetService,
                                       AiPricingProperties aiPricingProperties) {
        requirePricingFor(props.model(), aiPricingProperties);

        AnthropicClient sdk = AnthropicOkHttpClient.builder()
                .apiKey(props.apiKey())
                .maxRetries(props.maxRetries())
                .timeout(Timeout.builder()
                        .connect(props.connectTimeout())
                        .read(props.readTimeout())
                        .build())
                .build();

        AnthropicToolFactory toolFactory = new AnthropicToolFactory();

        AnthropicMessageFactory messageFactory = new AnthropicMessageFactory(
                props.model(), props.maxTokens(), toolFactory);

        AnthropicQuestionsReader questionsReader = new AnthropicQuestionsReader();
        AiUsageTracker usageTracker = new AiUsageTracker(props.model(), budgetService);

        return new AnthropicAiClient(sdk, messageFactory, questionsReader, promptProvider, executor, usageTracker);
    }

    /**
     * Fail-fast при старте: без цены на активную модель {@link BudgetService} упадёт NPE на первом же запросе.
     */
    private void requirePricingFor(AnthropicModel model, AiPricingProperties aiPricingProperties) {
        if (aiPricingProperties.rateFor(model.name()) == null) {
            throw new IllegalStateException(ErrorMessages.AI_PRICING_MISSING_FOR_MODEL.formatted(model));
        }
    }
}