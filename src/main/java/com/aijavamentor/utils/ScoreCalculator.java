package com.aijavamentor.utils;

import lombok.experimental.UtilityClass;

/**
 * Расчёты по баллам/статистике.
 */
@UtilityClass
public class ScoreCalculator {

    public double average(double totalScore, int totalSessions) {
        if (totalSessions == 0) {
            return 0.0;
        }
        return round(totalScore / totalSessions);
    }

    /**
     * Округление балла до двух знаков.
     */
    public double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}