package com.aijavamentor.client;

import com.aijavamentor.domain.enums.AnthropicModel;
import com.aijavamentor.service.BudgetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Учёт токенов вызова: логирует и передаёт в {@link BudgetService} для суточного лимита.
 */
@Slf4j
@RequiredArgsConstructor
public class AiUsageTracker {

    private final AnthropicModel model;
    private final BudgetService budgetService;

    public void record(AiTokenUsage usage) {
        log.debug("Anthropic usage — model: {}, input: {}, output: {}, cache_creation: {}, cache_read: {}",
                model, usage.inputTokens(), usage.outputTokens(), usage.cacheCreationTokens(), usage.cacheReadTokens());
        budgetService.recordUsage(model.name(), usage);
    }
}
