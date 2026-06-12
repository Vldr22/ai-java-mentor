package com.aijavamentor.ai_client;

import com.aijavamentor.domain.enums.LearningMode;
import org.springframework.stereotype.Component;


/**
 * Резолвер промптов по режиму обучения.
 * Вызывается только для режимов с AI-оценкой ответа — FLASHCARD оценивается
 * самооценкой пользователя и сюда не доходит (см. {@link com.aijavamentor.strategy.flashcard.FlashcardStrategy}).
 */
@Component
public class LearningModePromptResolver implements PromptResolver {

    @Override
    public String resolveSystemPrompt(LearningMode mode) {
        return switch (mode) {
            case QUIZ -> PromptLoader.SYSTEM_PROMPT_QUIZ;
            case FLASHCARD -> throw new IllegalStateException(
                    "FLASHCARD mode does not use AI feedback prompts");
            // TODO: case LIVE-CODING -> PromptLoader.SYSTEM_PROMPT_LIVECODING;
        };
    }

    @Override
    public String resolveFeedbackPrompt(LearningMode mode) {
        return switch (mode) {
            case QUIZ -> PromptLoader.FEEDBACK_QUIZ;
            case FLASHCARD -> throw new IllegalStateException(
                    "FLASHCARD mode does not use AI feedback prompts");
            // TODO: case LIVE-CODING -> PromptLoader.FEEDBACK_LIVECODING;
        };
    }
}
