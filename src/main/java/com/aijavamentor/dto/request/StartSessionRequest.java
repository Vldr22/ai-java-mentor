package com.aijavamentor.dto.request;

import com.aijavamentor.constants.ValidationMessages;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.TopicName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Запрос на старт новой сессии обучения")
public record StartSessionRequest(

        @Schema(description = "Тема вопросов", example = "OOP")
        @NotNull(message = ValidationMessages.TOPIC_REQUIRED)
        TopicName topicName,

        @Schema(description = "Режим обучения, определяет тип контента", example = "QUIZ")
        @NotNull(message = ValidationMessages.MODE_REQUIRED)
        LearningMode mode,

        @Schema(description = "Длина сессии", example = "MEDIUM")
        @NotNull(message = ValidationMessages.SESSION_LENGTH_REQUIRED)
        SessionLength sessionLength
) {
}
