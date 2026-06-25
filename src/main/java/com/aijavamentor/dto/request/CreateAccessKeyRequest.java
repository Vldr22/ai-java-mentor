package com.aijavamentor.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateAccessKeyRequest(
        @NotBlank
        String description
) {
}