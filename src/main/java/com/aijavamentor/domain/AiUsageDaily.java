package com.aijavamentor.domain;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Суточный расход на AI. Один документ на день, {@code id} - дата (ISO yyyy-MM-dd, UTC).
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "ai_usage_daily")
public class AiUsageDaily {

    @Id
    private String id;

    private long inputTokens;

    private long outputTokens;

    private long cacheCreationTokens;

    private long cacheReadTokens;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal costCents;

    private int requestCount;

    private LocalDateTime updatedAt;

    public static String todayId() {
        return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
    }
}