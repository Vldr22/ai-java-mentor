package com.aijavamentor.ai_client;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.strategy.FlashcardStrategy;
import org.springframework.stereotype.Component;

/**
 * Резолвер промптов по режиму обучения и типу контента.
 * Вызывается только для режимов с AI-оценкой ответа — FLASHCARD оценивается
 * самооценкой пользователя и сюда не доходит (см. {@link FlashcardStrategy}).
 */
@Component
public class LearningModePromptResolver implements PromptResolver {

    @Override
    public String resolveSystemPrompt(LearningMode mode) {
        return switch (mode) {
            case QUIZ -> PromptLoader.SYSTEM_PROMPT_QUIZ;
            case CODE_REVIEW -> PromptLoader.SYSTEM_PROMPT_CODE_REVIEW;
            case FLASHCARD -> throw new IllegalStateException(
                    "FLASHCARD mode does not use AI feedback prompts");
        };
    }

    @Override
    public String resolveFeedbackPrompt(LearningMode mode) {
        return switch (mode) {
            case QUIZ -> PromptLoader.FEEDBACK_QUIZ;
            case CODE_REVIEW -> PromptLoader.FEEDBACK_CODE_REVIEW;
            case FLASHCARD -> throw new IllegalStateException(
                    "FLASHCARD mode does not use AI feedback prompts");
        };
    }

    @Override
    public String resolveGenerationPrompt(ContentType contentType) {
        return switch (contentType) {
            case THEORY -> PromptLoader.GENERATE_QUESTION_QUIZ;
            case CODE_REVIEW -> PromptLoader.GENERATE_QUESTION_CODE_REVIEW;
        };
    }
}
