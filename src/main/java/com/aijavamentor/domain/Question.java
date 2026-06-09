package com.aijavamentor.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "questions")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Question {

    @Id
    private String id;

    @Indexed
    private String topicName;

    private String content;

    private String referenceAnswer;

    private int usedCount;

    private int bestScore;

    private String bestAnswer;

    private LocalDateTime lastUsedAt;

    private LocalDateTime createdAt;
}
