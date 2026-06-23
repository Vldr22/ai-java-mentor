package com.aijavamentor.client;

import com.aijavamentor.domain.enums.AnthropicModel;
import com.aijavamentor.properties.AiProperties.MaxTokensProperties;
import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.CacheControlEphemeral;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.TextBlockParam;
import com.anthropic.models.messages.Tool;
import com.anthropic.models.messages.ToolChoiceTool;

import java.util.List;
import java.util.Map;

/**
 * Сборка параметров запроса к Anthropic Messages API.
 * Инкапсулирует SDK-специфику: системный блок с prompt caching, модель, лимиты токенов,
 * схема инструмента для структурного вывода. Тексты промптов приходят уже готовыми.
 */
public class AnthropicMessageFactory {

    private final AnthropicModel model;
    private final MaxTokensProperties maxTokens;
    private final Tool questionsTool;

    public AnthropicMessageFactory(AnthropicModel model, MaxTokensProperties maxTokens) {
        this.model = model;
        this.maxTokens = maxTokens;
        this.questionsTool = buildQuestionsTool();
    }

    /**
     * Параметры генерации вопросов: форсирует структурный вывод через инструмент.
     */
    public MessageCreateParams questionParams(String systemText, String userText) {
        return baseParams(systemText, userText, maxTokens.generateQuestions())
                .addTool(questionsTool)
                .toolChoice(ToolChoiceTool.builder().name(QuestionsTool.NAME).build())
                .build();
    }

    /**
     * Параметры генерации фидбека.
     */
    public MessageCreateParams feedbackParams(String systemText, String userText) {
        return baseParams(systemText, userText, maxTokens.generateFeedback()).build();
    }

    private MessageCreateParams.Builder baseParams(String systemText, String userText, long maxTokensValue) {
        TextBlockParam systemBlock = TextBlockParam.builder()
                .text(systemText)
                .cacheControl(CacheControlEphemeral.builder()
                        .ttl(CacheControlEphemeral.Ttl.TTL_1H)
                        .build())
                .build();
        return MessageCreateParams.builder()
                .model(model.getModelId())
                .maxTokens(maxTokensValue)
                .systemOfTextBlockParams(List.of(systemBlock))
                .addUserMessage(userText);
    }

    private Tool buildQuestionsTool() {
        Tool.InputSchema.Properties properties = Tool.InputSchema.Properties.builder()
                .putAdditionalProperty(QuestionsTool.FIELD, JsonValue.from(Map.of(
                        "type", "array",
                        "description", QuestionsTool.FIELD_DESCRIPTION,
                        "items", Map.of("type", "string")
                )))
                .build();
        Tool.InputSchema schema = Tool.InputSchema.builder()
                .properties(properties)
                .required(List.of(QuestionsTool.FIELD))
                .build();
        return Tool.builder()
                .name(QuestionsTool.NAME)
                .description(QuestionsTool.DESCRIPTION)
                .inputSchema(schema)
                .build();
    }
}