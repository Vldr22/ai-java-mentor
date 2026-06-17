package com.aijavamentor.dto.request;

import com.aijavamentor.domain.enums.LearningMode;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Запрос на отправку ответа пользователя.
 * Sealed тип — конкретная реализация определяется по полю {@code mode}.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "mode", visible = true)
@JsonSubTypes({
        @JsonSubTypes.Type(value = QuizAnswerRequest.class, name = "QUIZ"),
        @JsonSubTypes.Type(value = FlashcardAnswerRequest.class, name = "FLASHCARD"),
        @JsonSubTypes.Type(value = CodeReviewAnswerRequest.class, name = "CODE_REVIEW")
})
public sealed interface SubmitAnswerRequest
        permits QuizAnswerRequest, FlashcardAnswerRequest, CodeReviewAnswerRequest {

    String questionId();

    LearningMode mode();
}
