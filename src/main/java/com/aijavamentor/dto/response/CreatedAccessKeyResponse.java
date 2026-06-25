package com.aijavamentor.dto.response;

public record CreatedAccessKeyResponse(
        String id,
        String key,
        String description
) {
}