package com.aijavamentor.domain;

import com.aijavamentor.domain.enums.SelfEvaluation;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Ответ пользователя на вопрос сессии. В QUIZ/CODE_REVIEW — оценка AI и фидбек,
 * в FLASHCARD — самооценка.
 */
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
    private String ownerId;

    @Indexed
    private String sessionId;

    private String questionId;

    private String userAnswer;

    private AiFeedback aiFeedback;

    private Integer score;

    private SelfEvaluation selfEvaluation;

    private LocalDateTime answeredAt;
}
