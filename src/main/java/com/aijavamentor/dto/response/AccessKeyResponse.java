package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.AccessKeyStatus;

import java.time.LocalDateTime;

public record AccessKeyResponse(
        String id,
        String description,
        AccessKeyStatus status,
        LocalDateTime createdAt
) {
}