package com.aijavamentor.client;

import com.aijavamentor.domain.enums.AiProvider;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.exception.AiServiceException;
import com.aijavamentor.prompt.PromptProvider;
import com.anthropic.client.AnthropicClient;
import com.anthropic.core.http.StreamResponse;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.MessageDeltaUsage;
import com.anthropic.models.messages.RawMessageStreamEvent;
import com.anthropic.models.messages.Usage;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;

/**
 * AI клиент для Anthropic Claude API через официальный SDK.
 * Тонкая оркестрация: резолвит промпты ({@link PromptProvider}), собирает запрос
 * ({@link AnthropicMessageFactory}), выполняет вызов и читает результат
 * ({@link AnthropicQuestionsReader}).
 */
@Slf4j
public class AnthropicAiClient implements AiClient {

    private static final String PROVIDER_NAME = AiProvider.ANTHROPIC.getDisplayName();

    private final AnthropicClient client;
    private final AnthropicMessageFactory messageFactory;
    private final AnthropicQuestionsReader responseReader;
    private final PromptProvider promptProvider;
    private final ExecutorService streamingExecutor;

    public AnthropicAiClient(AnthropicClient client, AnthropicMessageFactory messageFactory,
                             AnthropicQuestionsReader responseReader, PromptProvider promptProvider,
                             ExecutorService streamingExecutor) {
        this.client = client;
        this.messageFactory = messageFactory;
        this.responseReader = responseReader;
        this.promptProvider = promptProvider;
        this.streamingExecutor = streamingExecutor;
        log.debug("AnthropicAiClient initialized");
    }

    @Override
    public List<String> generateQuestions(String topicName, ContentType contentType, int count) {
        String systemText = promptProvider.systemPrompt(contentType);
        String userText = promptProvider.generationPrompt(contentType, topicName, count);
        Message message = callApi(messageFactory.questionParams(systemText, userText));
        return responseReader.readQuestions(message);
    }

    @Override
    public CompletableFuture<String> generateFeedbackStream(AiFeedbackRequest request, Consumer<String> onChunk) {
        String systemText = promptProvider.systemPrompt(request.contentType());
        String userText = promptProvider.feedbackPrompt(
                request.contentType(), request.question(), request.userAnswer());
        MessageCreateParams params = messageFactory.feedbackParams(systemText, userText);
        return CompletableFuture.supplyAsync(() -> streamFeedback(params, onChunk), streamingExecutor);
    }

    private Message callApi(MessageCreateParams params) {
        try {
            Message message = client.messages().create(params);
            logUsage(message.usage());
            return message;
        } catch (Exception e) {
            log.error("Anthropic API call failed: {}", e.getMessage(), e);
            throw AiServiceException.callFailed(PROVIDER_NAME);
        }
    }

    private String streamFeedback(MessageCreateParams params, Consumer<String> onChunk) {
        StringBuilder accumulated = new StringBuilder();
        try (StreamResponse<RawMessageStreamEvent> stream = client.messages().createStreaming(params)) {
            stream.stream()
                    .peek(event ->
                            event.messageDelta().ifPresent(delta -> logUsage(delta.usage())))
                    .flatMap(event -> event.contentBlockDelta().stream())
                    .flatMap(delta -> delta.delta().inputJson().stream())
                    .forEach(json -> {
                        String chunk = json.partialJson();
                        accumulated.append(chunk);
                        onChunk.accept(chunk);
                    });
        } catch (Exception e) {
            log.error("Anthropic streaming failed: {}", e.getMessage(), e);
            throw AiServiceException.streamFailed(PROVIDER_NAME);
        }
        return accumulated.toString();
    }

    private void logUsage(Usage usage) {
        log.debug("Anthropic usage — input: {}, output: {}, cache_creation: {}, cache_read: {}",
                usage.inputTokens(),
                usage.outputTokens(),
                usage.cacheCreationInputTokens().orElse(null),
                usage.cacheReadInputTokens().orElse(null));
    }

    private void logUsage(MessageDeltaUsage usage) {
        log.debug("Anthropic usage — output: {}", usage.outputTokens());
    }
}