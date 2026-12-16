package com.aijavamentor.domain;

import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.SessionStatus;
import com.aijavamentor.domain.enums.TopicName;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сессия обучения по теме и режиму. Накапливает отвеченные вопросы и итоговый средний балл.
 */
@Getter
@Builder
@Document(collection = "sessions")
@CompoundIndex(
        name = "owner_mode_idx",
        def = "{'ownerId': 1, 'mode': 1}"
)
public class Session {

    @Id
    private String id;

    @Indexed
    private String ownerId;

    @Indexed
    private TopicName topicName;

    private LearningMode mode;

    private SessionLength sessionLength;

    private SessionStatus status;

    private String processingId;

    private LocalDateTime processingStartedAt;

    private int totalQuestions;

    private Double averageScore;

    private List<String> questionIds;

    private LocalDateTime startedAt;

    private LocalDateTime finishedAt;
}
