package com.aijavamentor.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Созданный ключ доступа. Сырое значение возвращается один раз, в БД хранится только хэш")
public record CreatedAccessKeyResponse(
        @Schema(description = "Id ключа, он же ownerId данных владельца")
        String id,

        @Schema(description = "Сырой ключ доступа")
        String key,

        @Schema(description = "Для кого выдан ключ")
        String description
) {
}