package com.aijavamentor.client.anthropic;

import com.aijavamentor.client.tool.QuestionsTool;
import com.aijavamentor.domain.enums.AiProvider;
import com.aijavamentor.exception.AiParseException;
import com.aijavamentor.exception.AiServiceException;
import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.Message;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Чтение структурного вывода из ответа Anthropic.
 * Достаёт данные из входа инструмента (toolUse), без парсинга свободного текста.
 */
@Slf4j
public class AnthropicQuestionsReader {

    private static final String PROVIDER_NAME = AiProvider.ANTHROPIC.getDisplayName();
    private static final TypeReference<Map<String, List<String>>> QUESTIONS_TYPE = new TypeReference<>() {
    };

    /**
     * Извлекает сгенерированные вопросы из входа инструмента.
     */
    public List<String> readQuestions(Message message) {
        JsonValue input = toolInput(message);
        Map<String, List<String>> parsed;

        try {
            parsed = Objects.requireNonNull(input.convert(QUESTIONS_TYPE));
        } catch (Exception e) {
            log.warn("Failed to read questions from tool output", e);
            throw AiParseException.questionsParseFailed();
        }

        List<String> questions = parsed.get(QuestionsTool.FIELD_QUESTIONS);

        if (questions == null) {
            log.warn("Tool output has no '{}' field", QuestionsTool.FIELD_QUESTIONS);
            throw AiParseException.questionsParseFailed();
        }

        return questions;
    }

    private JsonValue toolInput(Message message) {
        return message.content().stream()
                .flatMap(block -> block.toolUse().stream())
                .findFirst()
                .orElseThrow(() -> AiServiceException.callFailed(PROVIDER_NAME))
                ._input();
    }
}