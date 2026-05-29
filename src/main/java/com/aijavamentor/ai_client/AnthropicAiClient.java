package com.aijavamentor.ai_client;

import com.aijavamentor.ai_client.dto.anthropic.AnthropicContent;
import com.aijavamentor.ai_client.dto.anthropic.AnthropicMessage;
import com.aijavamentor.ai_client.dto.anthropic.AnthropicRequest;
import com.aijavamentor.ai_client.dto.anthropic.AnthropicResponse;
import com.aijavamentor.exception.AiServiceException;
import com.aijavamentor.properties.AiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * AI клиент для Anthropic Claude API.
 * Использует нативный Anthropic Messages API с system prompt для контекста.
 */
@Slf4j
public class AnthropicAiClient implements AiClient {

    private static final String PROVIDER_NAME = "Anthropic";
    private static final String MESSAGES_URI = "/messages";
    private static final String ROLE_USER = "user";
    private static final String HEADER_API_KEY = "x-api-key";
    private static final String HEADER_VERSION = "anthropic-version";
    private static final String CONTENT_TYPE = "application/json";
    private static final String BASE_URL = "https://api.anthropic.com/v1";
    private static final String CONTENT_TYPE_TEXT = "text";
    private static final String JSON_FIELD_QUESTIONS = "questions";

    private static final String PARAM_TOPIC_NAME = "topicName";
    private static final String PARAM_COUNT = "count";
    private static final String PARAM_QUESTION = "question";
    private static final String PARAM_USER_ANSWER = "userAnswer";
    private static final String DEFAULT_COUNT = "1";

    private final RestClient restClient;
    private final AiProperties.AnthropicProperties props;
    private final PromptLoader promptLoader;
    private final ObjectMapper objectMapper;

    public AnthropicAiClient(AiProperties aiProperties, PromptLoader promptLoader,
                             ObjectMapper objectMapper) {
        this.props = aiProperties.anthropic();
        this.promptLoader = promptLoader;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder()
                .baseUrl(BASE_URL)
                .defaultHeader(HEADER_API_KEY, props.apiKey())
                .defaultHeader(HEADER_VERSION, props.version())
                .defaultHeader("Content-Type", CONTENT_TYPE)
                .build();
    }

    /**
     * Генерирует один вопрос по теме через Claude API.
     *
     * @param topicName название темы
     * @return текст вопроса
     */
    @Override
    public String generateQuestion(String topicName) {
        log.debug("Generating question for topic: {}", topicName);
        String prompt = promptLoader.getPrompt(PromptLoader.GENERATE_QUESTION, Map.of(
                PARAM_TOPIC_NAME, topicName,
                PARAM_COUNT, DEFAULT_COUNT
        ));
        return callApi(prompt);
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
        String response = callApi(prompt);
        return parseQuestions(response);
    }

    /**
     * Оценивает ответ пользователя через Claude API.
     *
     * @param question   текст вопроса
     * @param userAnswer ответ пользователя
     * @return JSON с оценкой и фидбеком
     */
    @Override
    public String evaluateAnswer(String question, String userAnswer) {
        log.debug("Evaluating answer for question: {}", question);
        String prompt = promptLoader.getPrompt(PromptLoader.EVALUATE_ANSWER, Map.of(
                PARAM_QUESTION, question,
                PARAM_USER_ANSWER, userAnswer
        ));
        return callApi(prompt);
    }

    private String callApi(String prompt) {
        log.debug("Calling Anthropic API");
        try {
            AnthropicRequest request = new AnthropicRequest(
                    props.model().getModelId(),
                    props.maxTokens(),
                    promptLoader.getPrompt(PromptLoader.SYSTEM_PROMPT, Map.of()),
                    List.of(new AnthropicMessage(ROLE_USER, prompt))
            );

            AnthropicResponse response = restClient.post()
                    .uri(MESSAGES_URI)
                    .body(request)
                    .retrieve()
                    .body(AnthropicResponse.class);

            return Objects.requireNonNull(response).content().stream()
                    .filter(c -> CONTENT_TYPE_TEXT.equals(c.type()))
                    .map(AnthropicContent::text)
                    .findFirst()
                    .orElseThrow(() -> AiServiceException.callFailed(PROVIDER_NAME));

        } catch (AiServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("Anthropic API call failed: {}", e.getMessage(), e);
            throw AiServiceException.callFailed(PROVIDER_NAME);
        }
    }

    private List<String> parseQuestions(String response) {
        try {
            String cleaned = AiResponseParser.cleanMarkdown(response);
            JsonNode root = objectMapper.readTree(cleaned);
            List<String> questions = new ArrayList<>();
            root.get(JSON_FIELD_QUESTIONS).forEach(node -> questions.add(node.asText()));
            return questions;
        } catch (Exception e) {
            log.error("Failed to parse questions batch: {}", response, e);
            throw AiServiceException.callFailed(PROVIDER_NAME);
        }
    }
}