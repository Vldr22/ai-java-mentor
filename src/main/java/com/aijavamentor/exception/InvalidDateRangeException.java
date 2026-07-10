package com.aijavamentor.exception;

import com.aijavamentor.constants.ErrorMessages;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class InvalidDateRangeException extends RuntimeException {

    private final LocalDate startDate;
    private final LocalDate endDate;

    private InvalidDateRangeException(String message, LocalDate startDate, LocalDate endDate) {
        super(message);
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public static InvalidDateRangeException startAfterEnd(LocalDate startDate, LocalDate endDate) {
        return new InvalidDateRangeException(
                String.format("%sstart: %s, end: %s", ErrorMessages.INVALID_DATE_RANGE, startDate, endDate),
                startDate, endDate);
    }
}
