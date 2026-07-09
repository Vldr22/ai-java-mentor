package com.aijavamentor.service;

import com.aijavamentor.client.AiTokenUsage;
import com.aijavamentor.constants.AiUsageKeys;
import com.aijavamentor.domain.AiUsageDaily;
import com.aijavamentor.exception.BudgetExceededException;
import com.aijavamentor.properties.AiPricingProperties;
import com.aijavamentor.properties.BudgetProperties;
import com.aijavamentor.repository.AiUsageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Суточный бюджет на AI: проверка лимита и учёт фактического расхода по токенам.
 */
@Service
@RequiredArgsConstructor
public class BudgetService {

    private static final int MILLION_TOKENS_SCALE = 6;

    private final AiUsageRepository aiUsageRepository;
    private final MongoTemplate mongoTemplate;
    private final AiPricingProperties aiPricingProperties;
    private final BudgetProperties budgetProperties;

    /**
     * Бросает {@link BudgetExceededException}, если суточный лимит уже исчерпан.
     */
    public void enforceBudget() {
        BigDecimal spentCents = aiUsageRepository.findById(AiUsageDaily.todayId())
                .map(AiUsageDaily::getCostCents)
                .orElse(BigDecimal.ZERO);

        BigDecimal limitCents = BigDecimal.valueOf(budgetProperties.dailyLimitCents());

        if (spentCents.compareTo(limitCents) >= 0) {
            throw BudgetExceededException.dailyLimitReached();
        }
    }

    /**
     * Атомарно добавляет фактический расход запроса к сегодняшнему документу.
     */
    public void recordUsage(String modelName, AiTokenUsage usage) {
        AiPricingProperties.Rate rate = aiPricingProperties.rateFor(modelName);
        BigDecimal costCents = costForTokens(usage.inputTokens(), rate.inputCentsPerMillionTokens())
                .add(costForTokens(usage.outputTokens(), rate.outputCentsPerMillionTokens()))
                .add(costForTokens(usage.cacheCreationTokens(), rate.cacheCreationCentsPerMillionTokens()))
                .add(costForTokens(usage.cacheReadTokens(), rate.cacheReadCentsPerMillionTokens()));

        Query query = Query.query(Criteria.where(AiUsageKeys.ID).is(AiUsageDaily.todayId()));

        Update update = new Update()
                .inc(AiUsageKeys.INPUT_TOKENS, usage.inputTokens())
                .inc(AiUsageKeys.OUTPUT_TOKENS, usage.outputTokens())
                .inc(AiUsageKeys.CACHE_CREATION_TOKENS, usage.cacheCreationTokens())
                .inc(AiUsageKeys.CACHE_READ_TOKENS, usage.cacheReadTokens())
                .inc(AiUsageKeys.COST_CENTS, costCents)
                .inc(AiUsageKeys.REQUEST_COUNT, 1)
                .set(AiUsageKeys.UPDATED_AT, LocalDateTime.now());

        mongoTemplate.upsert(query, update, AiUsageDaily.class);
    }

    /**
     * Стоимость токенов в центах: {@code tokens * centsPerMillionTokens / 1_000_000}.
     */
    private BigDecimal costForTokens(long tokens, BigDecimal centsPerMillionTokens) {
        return BigDecimal.valueOf(tokens)
                .multiply(centsPerMillionTokens)
                .movePointLeft(MILLION_TOKENS_SCALE);
    }
}
