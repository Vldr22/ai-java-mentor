package com.aijavamentor.properties;

import com.aijavamentor.domain.enums.AiProvider;
import com.aijavamentor.domain.enums.AnthropicModel;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.ai")
public record AiProperties(
        AiProvider provider,
        AnthropicProperties anthropic
) {

    public record AnthropicProperties(
            String apiKey,
            AnthropicModel model,
            int maxTokens,
            String version
    ) {}
}
