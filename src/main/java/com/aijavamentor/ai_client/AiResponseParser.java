package com.aijavamentor.ai_client;

import com.aijavamentor.domain.AiFeedback;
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

    private String cleanMarkdown(String response) {
        String trimmed = response.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline != -1) {
                String withoutOpening = trimmed.substring(firstNewline + 1);
                int closingFence = withoutOpening.lastIndexOf("\n```");
                if (closingFence != -1) {
                    return withoutOpening.substring(0, closingFence).trim();
                }
                return withoutOpening.trim();
            }
        }
        return trimmed;
    }

    /**
     * Парсит JSON ответ AI в доменный объект AiFeedback.
     *
     * @param response сырой ответ от AI
     * @return распарсенный фидбек
     * @throws AiParseException если парсинг не удался
     */
    public AiFeedback parseFeedback(String response) {
        try {
            String cleaned = cleanMarkdown(response);
            return objectMapper.readValue(cleaned, AiFeedback.class);
        } catch (Exception e) {
            log.error("Failed to parse AI feedback", e);
            log.debug("Raw AI feedback response: {}", response);
            throw AiParseException.feedbackParseFailed();
        }
    }


    /**
     * Парсит JSON ответ AI в список вопросов.
     *
     * @param response сырой JSON ответ от AI
     * @return список вопросов
     * @throws AiParseException если парсинг не удался
     */
    public List<String> parseQuestions(String response) {
        try {
            String cleaned = cleanMarkdown(response);
            JsonNode root = objectMapper.readTree(cleaned);
            List<String> questions = new ArrayList<>();
            root.get(FIELD_QUESTIONS).forEach(node -> questions.add(node.asText()));
            return questions;
        } catch (Exception e) {
            log.error("Failed to parse questions batch", e);
            log.debug("Raw questions batch response: {}", response);
            throw AiParseException.questionsParseFailed();
        }
    }
}
