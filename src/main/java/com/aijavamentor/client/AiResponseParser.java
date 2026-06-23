package com.aijavamentor.client;

import com.aijavamentor.domain.AiFeedback;
import com.aijavamentor.exception.AiParseException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Обработка ответов AI: снимает markdown-обёртку и парсит фидбек.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AiResponseParser {

    private final ObjectMapper objectMapper;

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
}