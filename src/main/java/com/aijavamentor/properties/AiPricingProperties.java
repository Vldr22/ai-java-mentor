package com.aijavamentor.properties;

import com.aijavamentor.domain.enums.AnthropicModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Цена за 1 млн токенов по моделям Anthropic (в центах). Ключ - тир модели ({@link AnthropicModel}).
 * Задавать цену нужно только для активной модели ({@code app.ai.anthropic.model}) - это проверяется
 * при сборке {@code AiClient} в {@code AiClientConfig}, а не здесь (тут неизвестно, какая активна).
 */
@Validated
@ConfigurationProperties(prefix = "app.ai.anthropic.pricing")
public record AiPricingProperties(
        @NotNull Map<AnthropicModel, @Valid Rate> rates
) {

    /**
     * Нейтральный доступ по имени модели - не тянет {@link AnthropicModel} в вызывающий код.
     */
    public Rate rateFor(String modelName) {
        return rates.get(AnthropicModel.valueOf(modelName));
    }

    public record Rate(
            @NotNull @PositiveOrZero BigDecimal inputCentsPerMillionTokens,
            @NotNull @PositiveOrZero BigDecimal outputCentsPerMillionTokens,
            @NotNull @PositiveOrZero BigDecimal cacheCreationCentsPerMillionTokens,
            @NotNull @PositiveOrZero BigDecimal cacheReadCentsPerMillionTokens
    ) {
    }
}