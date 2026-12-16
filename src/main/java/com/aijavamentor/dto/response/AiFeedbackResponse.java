package com.aijavamentor.dto.response;

import com.aijavamentor.domain.enums.CodeLanguage;
import com.aijavamentor.domain.enums.ExplanationType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "AI-оценка ответа")
public record AiFeedbackResponse(
        @Schema(description = "Балл по шкале 0-10")
        int score,

        @Schema(description = "Текстовый разбор ответа")
        String feedback,

        @Schema(description = "Структурированное объяснение: блоки текста и кода")
        List<ExplanationBlock> explanation
) {
    @Schema(description = "Блок объяснения: текст или фрагмент кода")
    public record ExplanationBlock(
            @Schema(description = "Тип блока")
            ExplanationType type,

            @Schema(description = "Содержимое блока")
            String content,

            @Schema(description = "Язык кода; заполнен только для блоков с кодом")
            CodeLanguage language
    ) {
    }
}