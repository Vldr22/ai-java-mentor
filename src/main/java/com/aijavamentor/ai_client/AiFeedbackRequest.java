package com.aijavamentor.ai_client;

import com.aijavamentor.domain.enums.LearningMode;

public record AiFeedbackRequest(
        String question,
        String userAnswer,
        LearningMode mode
) {}