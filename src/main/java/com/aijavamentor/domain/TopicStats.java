package com.aijavamentor.domain;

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
@Document(collection = "topic_stats")
public class TopicStats {

    @Id
    private String id;

    @Indexed(unique = true)
    private String topicName;

    private int totalSessions;

    private int totalQuestions;

    private Double averageScore;

    private double totalScore;

    private LocalDateTime lastPracticedAt;

}
