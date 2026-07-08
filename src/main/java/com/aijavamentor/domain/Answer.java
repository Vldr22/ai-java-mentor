package com.aijavamentor.domain;

import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SelfEvaluation;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Ответ пользователя на вопрос сессии. В QUIZ/CODE_REVIEW — оценка AI и фидбек,
 * в FLASHCARD — самооценка. {@code mode} денормализован с сессии — прямой подсчёт
 * отвеченных вопросов владельца по режиму (демо-лимиты) без join.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "answers")
@CompoundIndex(
        name = "owner_mode_idx",
        def = "{'ownerId': 1, 'mode': 1}"
)
public class Answer {

    @Id
    private String id;

    @Indexed
    private String ownerId;

    @Indexed
    private String sessionId;

    private LearningMode mode;

    private String questionId;

    private String userAnswer;

    private AiFeedback aiFeedback;

    private Integer score;

    private SelfEvaluation selfEvaluation;

    private LocalDateTime answeredAt;
}
