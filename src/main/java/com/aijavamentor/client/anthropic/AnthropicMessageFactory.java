package com.aijavamentor.client.anthropic;

import com.aijavamentor.client.tool.FeedbackTool;
import com.aijavamentor.client.tool.QuestionsTool;
import com.aijavamentor.domain.enums.AnthropicModel;
import com.aijavamentor.properties.AiProperties.MaxTokensProperties;
import com.anthropic.models.messages.CacheControlEphemeral;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.TextBlockParam;
import com.anthropic.models.messages.ToolChoiceTool;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Сборка параметров запроса к Anthropic Messages API.
 * Инкапсулирует SDK-специфику: системный блок с prompt caching, модель, лимиты токенов.
 * Схемы инструментов приходят готовыми из {@link AnthropicToolFactory}, тексты промптов - извне.
 */
@RequiredArgsConstructor
public class AnthropicMessageFactory {

    private final AnthropicModel model;
    private final MaxTokensProperties maxTokens;
    private final AnthropicToolFactory toolFactory;

    /**
     * Параметры генерации вопросов: форсирует структурный вывод через инструмент.
     */
    public MessageCreateParams questionParams(String systemText, String userText) {
        return baseParams(systemText, userText, maxTokens.generateQuestions())
                .addTool(toolFactory.questionsTool())
                .toolChoice(ToolChoiceTool.builder().name(QuestionsTool.NAME).build())
                .build();
    }

    /**
     * Параметры генерации фидбека: форсирует структурный вывод через инструмент.
     */
    public MessageCreateParams feedbackParams(String systemText, String userText) {
        return baseParams(systemText, userText, maxTokens.generateFeedback())
                .addTool(toolFactory.feedbackTool())
                .toolChoice(ToolChoiceTool.builder().name(FeedbackTool.NAME).build())
                .build();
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
}