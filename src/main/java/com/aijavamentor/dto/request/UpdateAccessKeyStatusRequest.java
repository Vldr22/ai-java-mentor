package com.aijavamentor.dto.request;

import com.aijavamentor.domain.enums.AccessKeyStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateAccessKeyStatusRequest(
        @NotNull
        AccessKeyStatus status
) {
}