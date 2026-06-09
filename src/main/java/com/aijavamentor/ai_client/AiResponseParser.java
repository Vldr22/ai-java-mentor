package com.aijavamentor.ai_client;

import com.aijavamentor.dto.response.AiFeedbackResponse;
import com.aijavamentor.exception.AiParseException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Утилита для обработки ответов AI.
 * Очищает markdown разметку, парсит фидбек и список вопросов.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AiResponseParser {

    private final ObjectMapper objectMapper;

    private static final String FIELD_QUESTIONS = "questions";

    /**
     * Убирает markdown блоки из ответа AI.
     */
    public String cleanMarkdown(String response) {
        return response
                .replaceAll("(?s)```json\\s*", "")
                .replaceAll("(?s)```\\s*", "")
                .trim();
    }

    /**
     * Парсит JSON ответ AI в объект AiFeedbackResponse.
     *
     * @param response сырой ответ от AI
     * @return распарсенный фидбек
     * @throws AiParseException если парсинг не удался
     */
    public AiFeedbackResponse parseFeedback(String response) {
        try {
            String cleaned = cleanMarkdown(response);
            return objectMapper.readValue(cleaned, AiFeedbackResponse.class);
        } catch (Exception e) {
            log.error("Failed to parse AI feedback: {}", response, e);
            throw AiParseException.feedbackParseFailed();
        }
    }


    /**
     * Парсит JSON ответ AI в список вопросов.
     *
     * @param response сырой JSON ответ от AI
     * @return список вопросов
     */
    public List<String> parseQuestions(String response) {
        try {
            String cleaned = cleanMarkdown(response);
            JsonNode root = objectMapper.readTree(cleaned);
            List<String> questions = new ArrayList<>();
            root.get(FIELD_QUESTIONS).forEach(node -> questions.add(node.asText()));
            return questions;
        } catch (Exception e) {
            log.error("Failed to parse questions batch: {}", response, e);
            throw AiParseException.questionsParseFailed();
        }
    }
}
