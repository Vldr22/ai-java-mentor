package com.aijavamentor.dto;

import com.aijavamentor.domain.enums.ApiResponseStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.ProblemDetail;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record CommonResponse<T>(
        T data,
        ApiResponseStatus status,
        ProblemDetail problemDetail,
        LocalDateTime timestamp
) {

    public static <T> CommonResponse<T> success(T data) {
        return new CommonResponse<>(data, ApiResponseStatus.SUCCESS, null, LocalDateTime.now());
    }

    public static <T> CommonResponse<T> error(ProblemDetail problemDetail) {
        return new CommonResponse<>(null, ApiResponseStatus.ERROR, problemDetail, LocalDateTime.now());
    }
}
