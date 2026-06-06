package com.aijavamentor.dto.request;

import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.TopicName;
import jakarta.validation.constraints.NotNull;

public record StartSessionRequest(

        @NotNull(message = "Тема не может быть пустой")
        TopicName topicName,

        @NotNull(message = "Режим не может быть пустым")
        LearningMode mode,

        @NotNull(message = "Длина сессии не может быть пустой")
        SessionLength sessionLength
) {
}
