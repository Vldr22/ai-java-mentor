package com.aijavamentor.service;

import com.aijavamentor.client.AiTokenUsage;
import com.aijavamentor.domain.enums.AnthropicModel;
import com.aijavamentor.properties.AiPricingProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AiCostCalculator - стоимость токенов по тарифам модели")
class AiCostCalculatorTest {

    private static final String MODEL = AnthropicModel.HAIKU.name();

    private final AiCostCalculator calculator = new AiCostCalculator(new AiPricingProperties(
            Map.of(AnthropicModel.HAIKU, new AiPricingProperties.Rate(
                    new BigDecimal("100"), new BigDecimal("500"),
                    new BigDecimal("200"), new BigDecimal("10")))));

    @Test
    @DisplayName("costOf - каждый тип токенов считается по своему тарифу")
    void costOf_shouldPriceEachTokenTypeSeparately() {
        // given
        AiTokenUsage usage = new AiTokenUsage(1_000_000, 1_000_000, 1_000_000, 1_000_000);

        // when
        BigDecimal cost = calculator.costOf(MODEL, usage);

        // then - 100 + 500 + 200 + 10 центов за миллион каждого типа
        assertThat(cost).isEqualByComparingTo("810");
    }

    @Test
    @DisplayName("costOf - дробная стоимость не округляется до целых центов")
    void costOf_shouldKeepFractionalCents() {
        // given
        AiTokenUsage usage = new AiTokenUsage(1500, 2000, 0, 0);

        // when
        BigDecimal cost = calculator.costOf(MODEL, usage);

        // then - 0.15 + 1.00 цента
        assertThat(cost).isEqualByComparingTo("1.15");
    }
}