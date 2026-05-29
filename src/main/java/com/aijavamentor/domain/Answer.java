package com.aijavamentor.domain;

import com.aijavamentor.domain.enums.SelfEvaluation;
import com.aijavamentor.dto.response.AiFeedbackResponse;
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
@Document(collection = "answers")
public class Answer {

    @Id
    private String id;

    @Indexed
    private String sessionId;

    private String questionId;

    private String userAnswer;

    private AiFeedbackResponse aiFeedback;

    private Integer score;

    private SelfEvaluation selfEvaluation;

    private LocalDateTime answeredAt;
}
