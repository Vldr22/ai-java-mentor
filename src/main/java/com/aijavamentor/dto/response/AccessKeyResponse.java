package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.AccessKeyStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Ключ доступа в списке (без хэша и сырого значения)")
public record AccessKeyResponse(
        @Schema(description = "Id ключа, он же ownerId данных владельца")
        String id,

        @Schema(description = "Для кого выдан ключ")
        String description,

        @Schema(description = "Статус ключа")
        AccessKeyStatus status,

        @Schema(description = "Дата создания")
        LocalDateTime createdAt
) {
}