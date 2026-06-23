package com.aijavamentor.prompt;

import com.aijavamentor.domain.enums.ContentType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Поставщик готовых промптов по типу контента: выбирает нужный {@link PromptName}
 * и отдаёт текст с подставленными плейсхолдерами. Скрывает за собой загрузку и резолв.
 */
@Component
@RequiredArgsConstructor
public class PromptProvider {

    private static final String PARAM_TOPIC_NAME = "topicName";
    private static final String PARAM_COUNT = "count";
    private static final String PARAM_QUESTION = "question";
    private static final String PARAM_USER_ANSWER = "userAnswer";

    private final PromptLoader promptLoader;

    public String systemPrompt(ContentType contentType) {
        return promptLoader.getPrompt(systemPromptName(contentType), Map.of());
    }

    public String generationPrompt(ContentType contentType, String topicName, int count) {
        return promptLoader.getPrompt(generationPromptName(contentType), Map.of(
                PARAM_TOPIC_NAME, topicName,
                PARAM_COUNT, String.valueOf(count)
        ));
    }

    public String feedbackPrompt(ContentType contentType, String question, String userAnswer) {
        return promptLoader.getPrompt(feedbackPromptName(contentType), Map.of(
                PARAM_QUESTION, question,
                PARAM_USER_ANSWER, userAnswer
        ));
    }

    private PromptName systemPromptName(ContentType contentType) {
        return switch (contentType) {
            case THEORY -> PromptName.SYSTEM_QUIZ;
            case CODE_REVIEW -> PromptName.SYSTEM_CODE_REVIEW;
        };
    }

    private PromptName generationPromptName(ContentType contentType) {
        return switch (contentType) {
            case THEORY -> PromptName.GENERATE_QUESTION_QUIZ;
            case CODE_REVIEW -> PromptName.GENERATE_QUESTION_CODE_REVIEW;
        };
    }

    private PromptName feedbackPromptName(ContentType contentType) {
        return switch (contentType) {
            case THEORY -> PromptName.FEEDBACK_QUIZ;
            case CODE_REVIEW -> PromptName.FEEDBACK_CODE_REVIEW;
        };
    }
}
