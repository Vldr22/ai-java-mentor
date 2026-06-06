package com.aijavamentor.domain;

import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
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
@Document(collection = "sessions")
public class Session {

    @Id
    private String id;

    @Indexed
    private String topicName;

    private LearningMode mode;

    private SessionLength sessionLength;

    private int totalQuestions;

    private int correctAnswers;

    private Double averageScore;

    private LocalDateTime startedAt;

    private LocalDateTime finishedAt;
}
