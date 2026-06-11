package com.aijavamentor.ai_client;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.messages.*;
import com.aijavamentor.exception.AiServiceException;
import com.aijavamentor.properties.AiProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * AI клиент для Anthropic Claude API.
 * Использует официальный Anthropic Java SDK.
 * Поддерживает prompt caching (cache_control на system prompt, ttl 1h),
 * раздельные лимиты токенов по типу задачи и логирование usage.
 */
@Slf4j
public class AnthropicAiClient implements AiClient {

    private static final String PROVIDER_NAME = "Anthropic";
    private static final String PARAM_TOPIC_NAME = "topicName";
    private static final String PARAM_COUNT = "count";
    private static final String PARAM_QUESTION = "question";
    private static final String PARAM_USER_ANSWER = "userAnswer";

    private final AiProperties.AnthropicProperties props;
    private final PromptLoader promptLoader;
    private final PromptResolver promptResolver;
    private final AnthropicClient client;

    public AnthropicAiClient(AiProperties aiProperties, PromptLoader promptLoader,
                             PromptResolver promptResolver) {
        this.props = aiProperties.anthropic();
        this.promptLoader = promptLoader;
        this.promptResolver = promptResolver;
        this.client = AnthropicOkHttpClient.builder()
                .apiKey(props.apiKey())
                .build();
        log.debug("AnthropicAiClient initialized, model: {}", props.model().getModelId());
    }

    /**
     * Генерирует батч вопросов по теме за один API запрос.
     */
    @Override
    public String generateQuestions(String topicName, int count) {
        String userPrompt = promptLoader.getPrompt(PromptLoader.GENERATE_QUESTION_QUIZ, Map.of(
                PARAM_TOPIC_NAME, topicName,
                PARAM_COUNT, String.valueOf(count)
        ));
        return callApi(new AnthropicApiCall(
                userPrompt,
                PromptLoader.SYSTEM_PROMPT_QUIZ,
                props.maxTokens().generateQuestions()
        ));
    }

    /**
     * Оценивает ответ пользователя синхронно.
     */
    @Override
    public String evaluateAnswerSync(AiEvaluationRequest request) {
        return callApi(buildEvaluationApiRequest(request));
    }

    /**
     * Оценивает ответ пользователя в режиме стриминга.
     * Отправляет дельты текста в SseEmitter по мере генерации.
     * Накапливает полный текст и возвращает его по завершению стрима.
     */
    @Override
    public CompletableFuture<String> evaluateAnswerStream(AiEvaluationRequest request, SseEmitter emitter) {
        AnthropicApiCall apiCall = buildEvaluationApiRequest(request);

        return CompletableFuture.supplyAsync(() -> {
            StringBuilder accumulated = new StringBuilder();
            try (var stream = client.messages().createStreaming(buildParams(apiCall))) {
                stream.stream()
                        .peek(event -> event.messageDelta()
                                .ifPresent(delta -> logUsage(delta.usage())))
                        .flatMap(event -> event.contentBlockDelta().stream())
                        .flatMap(delta -> delta.delta().text().stream())
                        .forEach(text -> {
                            String chunk = text.text();
                            accumulated.append(chunk);
                            try {
                                emitter.send(SseEmitter.event().data(chunk));
                            } catch (Exception e) {
                                log.error("Error sending SSE event: {}", e.getMessage());
                            }
                        });
            } catch (Exception e) {
                log.error("SSE streaming error: {}", e.getMessage(), e);
                emitter.completeWithError(AiServiceException.streamFailed(PROVIDER_NAME));
                throw AiServiceException.streamFailed(PROVIDER_NAME);
            }
            return accumulated.toString();
        });
    }

    private AnthropicApiCall buildEvaluationApiRequest(AiEvaluationRequest request) {
        String userPrompt = promptLoader.getPrompt(
                promptResolver.resolveEvaluatePrompt(request.mode()), Map.of(
                        PARAM_QUESTION, request.question(),
                        PARAM_USER_ANSWER, request.userAnswer()
                ));
        return new AnthropicApiCall(
                userPrompt,
                promptResolver.resolveSystemPrompt(request.mode()),
                props.maxTokens().evaluateAnswer()
        );
    }

    private String callApi(AnthropicApiCall request) {
        try {
            Message message = client.messages().create(buildParams(request));
            logUsage(message.usage());
            return message.content().stream()
                    .flatMap(block -> block.text().stream())
                    .map(TextBlock::text)
                    .findFirst()
                    .orElseThrow(() -> AiServiceException.callFailed(PROVIDER_NAME));
        } catch (AiServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("Anthropic API call failed: {}", e.getMessage(), e);
            throw AiServiceException.callFailed(PROVIDER_NAME);
        }
    }

    private MessageCreateParams buildParams(AnthropicApiCall request) {
        String systemPromptText = promptLoader.getPrompt(request.systemPromptName(), Map.of());
        TextBlockParam systemBlock = TextBlockParam.builder()
                .text(systemPromptText)
                .cacheControl(CacheControlEphemeral.builder()
                        .ttl(CacheControlEphemeral.Ttl.TTL_1H)
                        .build())
                .build();
        return MessageCreateParams.builder()
                .model(props.model().getModelId())
                .maxTokens(request.maxTokens())
                .systemOfTextBlockParams(List.of(systemBlock))
                .addUserMessage(request.userPrompt())
                .build();
    }

    private void logUsage(Usage usage) {
        log.debug("Anthropic usage — input: {}, output: {}, cache_creation: {}, cache_read: {}",
                usage.inputTokens(),
                usage.outputTokens(),
                usage.cacheCreationInputTokens().orElse(null),
                usage.cacheReadInputTokens().orElse(null)
        );
    }

    private void logUsage(MessageDeltaUsage usage) {
        log.debug("Anthropic usage — output: {}", usage.outputTokens());
    }
}