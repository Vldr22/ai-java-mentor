package com.aijavamentor.exception;

import com.aijavamentor.constants.ErrorMessages;

/**
 * Суточный бюджет на AI исчерпан - фидбек/генерация недоступны до сброса счётчика.
 */
public class BudgetExceededException extends RuntimeException {

    private BudgetExceededException(String message) {
        super(message);
    }

    public static BudgetExceededException dailyLimitReached() {
        return new BudgetExceededException(ErrorMessages.AI_BUDGET_EXCEEDED);
    }
}