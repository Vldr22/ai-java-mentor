package com.aijavamentor.dto.request;

import com.aijavamentor.constants.ValidationMessages;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.TopicName;
import jakarta.validation.constraints.NotNull;

public record StartSessionRequest(

        @NotNull(message = ValidationMessages.TOPIC_REQUIRED)
        TopicName topicName,

        @NotNull(message = ValidationMessages.MODE_REQUIRED)
        LearningMode mode,

        @NotNull(message = ValidationMessages.SESSION_LENGTH_REQUIRED)
        SessionLength sessionLength
) {
}
