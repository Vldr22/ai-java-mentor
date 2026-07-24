package com.aijavamentor.service;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.client.AiTokenUsage;
import com.aijavamentor.domain.AiUsageDaily;
import com.aijavamentor.domain.enums.AnthropicModel;
import com.aijavamentor.repository.AiUsageRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Ожидаемые суммы считаются по ставке HAIKU из application.yml (100 ¢/млн input-токенов):
 * 1500 токенов -> 0.15 цента.
 */
@DisplayName("BudgetService IT - учёт расхода на AI в реальной Mongo")
class BudgetServiceIT extends BaseIntegrationTest {

    private static final String MODEL = AnthropicModel.HAIKU.name();

    @Autowired
    private BudgetService budgetService;

    @Autowired
    private AiUsageRepository aiUsageRepository;

    @Test
    @DisplayName("recordUsage - сохраняет точную стоимость и токены в документ дня")
    void recordUsage_shouldPersistExactCost() {
        // when
        budgetService.recordUsage(MODEL, new AiTokenUsage(1500, 0, 0, 0));

        // then
        AiUsageDaily saved = aiUsageRepository.findById(AiUsageDaily.todayId()).orElseThrow();
        assertThat(saved.getCostCents()).isEqualByComparingTo("0.15");
        assertThat(saved.getInputTokens()).isEqualTo(1500);
        assertThat(saved.getRequestCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("recordUsage - атомарно накапливает расход при нескольких вызовах")
    void recordUsage_shouldAccumulate_whenCalledMultipleTimes() {
        // when
        budgetService.recordUsage(MODEL, new AiTokenUsage(1500, 0, 0, 0));
        budgetService.recordUsage(MODEL, new AiTokenUsage(1500, 0, 0, 0));

        // then
        AiUsageDaily saved = aiUsageRepository.findById(AiUsageDaily.todayId()).orElseThrow();
        assertThat(saved.getCostCents()).isEqualByComparingTo("0.30");
        assertThat(saved.getInputTokens()).isEqualTo(3000);
        assertThat(saved.getRequestCount()).isEqualTo(2);
    }
}
