package com.aijavamentor.dto.response;

/**
 * Клиентская конфигурация — лимиты и параметры, нужные фронтенду.
 */
public record ClientConfigResponse(
        int maxAnswerLength
) {
}
