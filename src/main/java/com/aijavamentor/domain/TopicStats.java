package com.aijavamentor.domain;

import com.aijavamentor.domain.enums.ContentType;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "topic_stats")
@CompoundIndex(name = "topic_content_type_idx", def = "{'topicName': 1, 'contentType': 1}", unique = true)
public class TopicStats {

    @Id
    private String id;

    private String topicName;
    private ContentType contentType;

    private int totalSessions;

    private int totalQuestions;

    private Double averageScore;

    private double totalScore;

    private LocalDateTime lastPracticedAt;

}
