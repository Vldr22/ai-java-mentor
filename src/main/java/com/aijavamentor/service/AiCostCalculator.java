package com.aijavamentor.service;

import com.aijavamentor.client.AiTokenUsage;
import com.aijavamentor.properties.AiPricingProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Стоимость AI-запроса в центах по тарифам модели.
 */
@Service
@RequiredArgsConstructor
public class AiCostCalculator {

    private static final int MILLION_TOKENS_SCALE = 6;

    private final AiPricingProperties aiPricingProperties;

    /**
     * Суммарная стоимость input/output/cache-токенов по своим тарифам.
     */
    public BigDecimal costOf(String modelName, AiTokenUsage usage) {
        AiPricingProperties.Rate rate = aiPricingProperties.rateFor(modelName);
        return costForTokens(usage.inputTokens(), rate.inputCentsPerMillionTokens())
                .add(costForTokens(usage.outputTokens(), rate.outputCentsPerMillionTokens()))
                .add(costForTokens(usage.cacheCreationTokens(), rate.cacheCreationCentsPerMillionTokens()))
                .add(costForTokens(usage.cacheReadTokens(), rate.cacheReadCentsPerMillionTokens()));
    }

    private BigDecimal costForTokens(long tokens, BigDecimal centsPerMillionTokens) {
        return BigDecimal.valueOf(tokens)
                .multiply(centsPerMillionTokens)
                .movePointLeft(MILLION_TOKENS_SCALE);
    }
}