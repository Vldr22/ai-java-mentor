package com.aijavamentor.client.anthropic;

import com.aijavamentor.client.*;
import com.aijavamentor.domain.enums.AiProvider;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.exception.AiServiceException;
import com.aijavamentor.prompt.PromptProvider;
import com.anthropic.client.AnthropicClient;
import com.anthropic.core.http.StreamResponse;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.RawMessageStreamEvent;
import com.anthropic.models.messages.Usage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * AI клиент для Anthropic Claude API через официальный SDK.
 * Тонкая оркестрация: резолвит промпты ({@link PromptProvider}), собирает запрос
 * ({@link AnthropicMessageFactory}), выполняет вызов и читает результат
 * ({@link AnthropicQuestionsReader}).
 */
@Slf4j
@RequiredArgsConstructor
public class AnthropicAiClient implements AiClient {

    private static final String PROVIDER_NAME = AiProvider.ANTHROPIC.getDisplayName();

    private final AnthropicClient client;
    private final AnthropicMessageFactory messageFactory;
    private final AnthropicQuestionsReader responseReader;
    private final PromptProvider promptProvider;
    private final ExecutorService streamingExecutor;
    private final AiUsageTracker usageTracker;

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
            Usage usage = message.usage();
            usageTracker.record(new AiTokenUsage(
                    usage.inputTokens(),
                    usage.outputTokens(),
                    usage.cacheCreationInputTokens().orElse(0L),
                    usage.cacheReadInputTokens().orElse(0L)));
            return message;
        } catch (Exception e) {
            log.error("Anthropic API call failed: {}", e.getMessage(), e);
            throw AiServiceException.callFailed(PROVIDER_NAME);
        }
    }

    private String streamFeedback(MessageCreateParams params, Consumer<String> onChunk) {
        StringBuilder accumulated = new StringBuilder();
        AtomicLong inputTokens = new AtomicLong();
        AtomicLong outputTokens = new AtomicLong();
        AtomicLong cacheCreationTokens = new AtomicLong();
        AtomicLong cacheReadTokens = new AtomicLong();

        try (StreamResponse<RawMessageStreamEvent> stream = client.messages().createStreaming(params)) {
            stream.stream()
                    .peek(event -> event.messageStart().ifPresent(start -> {
                        Usage usage = start.message().usage();
                        inputTokens.set(usage.inputTokens());
                        cacheCreationTokens.set(usage.cacheCreationInputTokens().orElse(0L));
                        cacheReadTokens.set(usage.cacheReadInputTokens().orElse(0L));
                    }))
                    .peek(event -> event.messageDelta().ifPresent(delta ->
                            outputTokens.set(delta.usage().outputTokens())))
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

        usageTracker.record(new AiTokenUsage(
                inputTokens.get(), outputTokens.get(), cacheCreationTokens.get(), cacheReadTokens.get()));
        return accumulated.toString();
    }
}