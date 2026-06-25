package com.aijavamentor.domain;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Персональная агрегированная статистика владельца по паре (тема, тип контента).
 * Ключ — (ownerId, topicName, contentType). Средний балл вычисляется на чтении
 * из сумм, в БД не хранится.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "topic_stats")
@CompoundIndex(
        name = "owner_topic_content_type_idx",
        def = "{'ownerId': 1, 'topicName': 1, 'contentType': 1}",
        unique = true
)
public class TopicStats {

    @Id
    private String id;

    private String ownerId;

    private TopicName topicName;

    private ContentType contentType;

    private int totalSessions;

    private int totalQuestions;

    private double totalScore;

    private LocalDateTime lastPracticedAt;

}
