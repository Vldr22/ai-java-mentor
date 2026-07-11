package com.aijavamentor.domain;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.jackson.Jacksonized;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Вопрос из пула темы. Лучший ответ, заработанный в QUIZ (оценка AI ≥ exemplaryMinScore),
 * служит эталоном для FLASHCARD. {@link Jacksonized} — десериализация из Redis-кэша идёт
 * через билдер (no-arg конструктора нет).
 */
@Getter
@Builder
@Jacksonized
@Document(collection = "questions")
@CompoundIndex(name = "topic_content_type_idx", def = "{'topicName': 1, 'contentType': 1}")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Question {

    @Id
    private String id;

    private TopicName topicName;

    private ContentType contentType;

    private String content;

    private int usedCount;

    private int bestScore;

    private String bestAnswer;

    private LocalDateTime lastUsedAt;

    private LocalDateTime createdAt;
}
