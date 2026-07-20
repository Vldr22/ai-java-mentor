package com.aijavamentor.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

@DisplayName("ScoreCalculator - расчёты по баллам")
class ScoreCalculatorTest {

    private static final double PRECISION = 0.0001;

    @ParameterizedTest
    @CsvSource({
            "20.0, 0, 0.0",
            "20.0, 3, 6.67",
            "0.0,  5, 0.0"
    })
    @DisplayName("average - средний балл, округлённый (0 при отсутствии сессий)")
    void average_shouldComputeRoundedAverage(double totalScore, int totalSessions, double expected) {
        assertThat(ScoreCalculator.average(totalScore, totalSessions)).isEqualTo(expected, within(PRECISION));
    }

    @ParameterizedTest
    @CsvSource({
            "6.666, 6.67",
            "6.664, 6.66",
            "5.0,   5.0"
    })
    @DisplayName("round - округляет до двух знаков")
    void round_shouldRoundToTwoDecimals(double input, double expected) {
        assertThat(ScoreCalculator.round(input)).isEqualTo(expected, within(PRECISION));
    }
}
