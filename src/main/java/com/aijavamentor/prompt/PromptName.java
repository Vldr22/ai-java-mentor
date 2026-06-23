package com.aijavamentor.prompt;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Перечень промптов к AI. Каждое значение знает имя своего файла в resources/prompts.
 */
@Getter
@RequiredArgsConstructor
public enum PromptName {

    SYSTEM_QUIZ("system-prompt-quiz"),
    FEEDBACK_QUIZ("feedback-quiz"),
    GENERATE_QUESTION_QUIZ("generate-question-quiz"),

    SYSTEM_CODE_REVIEW("system-prompt-code-review"),
    FEEDBACK_CODE_REVIEW("feedback-code-review"),
    GENERATE_QUESTION_CODE_REVIEW("generate-question-code-review");

    private final String fileName;
}