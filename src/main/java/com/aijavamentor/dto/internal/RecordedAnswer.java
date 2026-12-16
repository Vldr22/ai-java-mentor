package com.aijavamentor.dto.internal;

import com.aijavamentor.domain.Answer;

public record RecordedAnswer(
        Answer answer,
        boolean sessionCompleted
) {
}
