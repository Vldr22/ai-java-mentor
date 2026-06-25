package com.aijavamentor.dto.internal;

import com.aijavamentor.domain.AccessKey;

/**
 * Результат создания ключа: сырой ключ (показывается один раз) и сохранённая сущность.
 */
public record CreatedAccessKey(
        String rawKey,
        AccessKey accessKey
) {
}