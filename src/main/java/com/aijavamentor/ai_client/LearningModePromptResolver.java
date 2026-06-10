package com.aijavamentor.ai_client;

import com.aijavamentor.domain.enums.LearningMode;
import org.springframework.stereotype.Component;


/**
 * Резолвер промптов по режиму обучения.
 * При добавлении нового режима:
 * 1. Добавить case в resolveSystemPrompt и resolveEvaluatePrompt
 * 2. Добавить константы в PromptLoader
 * 3. Создать файлы промптов в resources/prompts/
 */
@Component
public class LearningModePromptResolver implements PromptResolver {

    @Override
    public String resolveSystemPrompt(LearningMode mode) {
        return switch (mode) {
            case QUIZ, FLASHCARD -> PromptLoader.SYSTEM_PROMPT_QUIZ;
            // TODO: case LIVECODING -> PromptLoader.SYSTEM_PROMPT_LIVECODING;
        };
    }

    @Override
    public String resolveEvaluatePrompt(LearningMode mode) {
        return switch (mode) {
            case QUIZ, FLASHCARD -> PromptLoader.EVALUATE_ANSWER_QUIZ;
            // TODO: case LIVECODING -> PromptLoader.EVALUATE_ANSWER_LIVECODING;
        };
    }
}
