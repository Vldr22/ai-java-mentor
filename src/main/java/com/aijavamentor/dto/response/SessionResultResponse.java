package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.SessionStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Итог завершённой сессии")
public record SessionResultResponse(
        @Schema(description = "Id сессии")
        String sessionId,

        @Schema(description = "Тема")
        String topicName,

        @Schema(description = "Режим обучения")
        LearningMode mode,

        @Schema(description = "Длина сессии")
        SessionLength sessionLength,

        @Schema(description = "Состояние жизненного цикла сессии")
        SessionStatus status,

        @Schema(description = "Сколько вопросов отвечено")
        int totalQuestions,

        @Schema(description = "Итоговый средний балл по шкале 0-10")
        Double averageScore,

        @Schema(description = "Сводка по отвеченным вопросам")
        List<AnsweredQuestionSummary> answers
) {
}
