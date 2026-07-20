package com.aijavamentor.service;

import com.aijavamentor.domain.AiUsageDaily;
import com.aijavamentor.exception.BudgetExceededException;
import com.aijavamentor.properties.BudgetProperties;
import com.aijavamentor.repository.AiUsageRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("BudgetService - суточный бюджет на AI")
class BudgetServiceTest {

    private static final int DAILY_LIMIT_CENTS = 50;

    @Mock
    private AiUsageRepository aiUsageRepository;

    @Mock
    private BudgetProperties budgetProperties;

    @InjectMocks
    private BudgetService budgetService;

    @Test
    @DisplayName("enforceBudget - бросает исключение когда суточный лимит исчерпан")
    void enforceBudget_shouldThrow_whenLimitReached() {
        // given
        AiUsageDaily spent = AiUsageDaily.builder().costCents(BigDecimal.valueOf(DAILY_LIMIT_CENTS)).build();
        when(aiUsageRepository.findById(anyString())).thenReturn(Optional.of(spent));
        when(budgetProperties.dailyLimitCents()).thenReturn(DAILY_LIMIT_CENTS);

        // when & then
        assertThatThrownBy(() -> budgetService.enforceBudget())
                .isInstanceOf(BudgetExceededException.class);
    }

    @Test
    @DisplayName("enforceBudget - пропускает когда за сегодня расхода ещё не было")
    void enforceBudget_shouldPass_whenBelowLimit() {
        // given
        when(aiUsageRepository.findById(anyString())).thenReturn(Optional.empty());
        when(budgetProperties.dailyLimitCents()).thenReturn(DAILY_LIMIT_CENTS);

        // when & then
        assertThatNoException().isThrownBy(() -> budgetService.enforceBudget());
    }
}
