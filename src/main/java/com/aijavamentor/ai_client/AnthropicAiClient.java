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
 * Поддерживает синхронную генерацию вопросов и стриминговую оценку ответов.
 */
@Slf4j
public class AnthropicAiClient implements AiClient {

    private static final String PROVIDER_NAME = "Anthropic";
    private static final String PARAM_TOPIC_NAME = "topicName";
    private static final String PARAM_COUNT = "count";
    private static final String PARAM_QUESTION = "question";
    private static final String PARAM_USER_ANSWER = "userAnswer";

    private final AnthropicClient client;
    private final AiProperties.AnthropicProperties props;
    private final PromptLoader promptLoader;

    public AnthropicAiClient(AiProperties aiProperties, PromptLoader promptLoader) {
        this.props = aiProperties.anthropic();
        this.promptLoader = promptLoader;
        this.client = AnthropicOkHttpClient.builder()
                .apiKey(props.apiKey())
                .build();
    }

    /**
     * Генерирует батч вопросов по теме за один API запрос.
     *
     * @param topicName название темы
     * @param count     количество вопросов
     * @return список вопросов
     */
    @Override
    public List<String> generateQuestions(String topicName, int count) {
        log.debug("Generating batch of {} questions for topic: {}", count, topicName);
        String prompt = promptLoader.getPrompt(PromptLoader.GENERATE_QUESTION, Map.of(
                PARAM_TOPIC_NAME, topicName,
                PARAM_COUNT, String.valueOf(count)
        ));
        return AiResponseParser.parseQuestions(callApi(prompt));
    }

    /**
     * Оценивает ответ пользователя синхронно.
     *
     * @param question   текст вопроса
     * @param userAnswer ответ пользователя
     * @return JSON строка с оценкой и фидбеком
     */
    @Override
    public String evaluateAnswerSync(String question, String userAnswer) {
        log.debug("Evaluating answer synchronously");
        String prompt = promptLoader.getPrompt(PromptLoader.EVALUATE_ANSWER, Map.of(
                PARAM_QUESTION, question,
                PARAM_USER_ANSWER, userAnswer
        ));
        return callApi(prompt);
    }

    /**
     * Оценивает ответ пользователя в режиме стриминга.
     * Отправляет дельты текста в SseEmitter по мере генерации.
     * Накапливает полный текст ответа и возвращает его по завершению стрима.
     *
     * @param question   текст вопроса
     * @param userAnswer ответ пользователя
     * @param emitter    SSE emitter для отправки данных клиенту
     * @return полный накопленный текст ответа AI
     */
    @Override
    public CompletableFuture<String> evaluateAnswerStream(String question, String userAnswer, SseEmitter emitter) {
        log.debug("Streaming answer evaluation");
        String prompt = promptLoader.getPrompt(PromptLoader.EVALUATE_ANSWER, Map.of(
                PARAM_QUESTION, question,
                PARAM_USER_ANSWER, userAnswer
        ));

        return CompletableFuture.supplyAsync(() -> {
            StringBuilder accumulated = new StringBuilder();

            try (var stream = client.messages().createStreaming(buildParams(prompt))) {
                stream.stream()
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

    /**
     * Выполняет синхронный запрос к Anthropic API.
     *
     * @param prompt текст запроса
     * @return текстовый ответ модели
     */
    private String callApi(String prompt) {
        try {
            return client.messages().create(buildParams(prompt))
                    .content().stream()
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

    /**
     * Строит параметры запроса к Anthropic API.
     *
     * @param prompt текст запроса
     * @return параметры запроса
     */
    private MessageCreateParams buildParams(String prompt) {
        return MessageCreateParams.builder()
                .model(props.model().getModelId())
                .maxTokens(props.maxTokens())
                .system(promptLoader.getPrompt(PromptLoader.SYSTEM_PROMPT, Map.of()))
                .addUserMessage(prompt)
                .build();
    }
}