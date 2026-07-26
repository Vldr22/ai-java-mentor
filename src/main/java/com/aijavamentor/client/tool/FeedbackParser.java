package com.aijavamentor.client.tool;

import com.aijavamentor.domain.AiFeedback;
import com.aijavamentor.exception.AiParseException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Разбор структурного AI-фидбека: JSON инструмента в доменный {@link AiFeedback}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FeedbackParser {

    private final ObjectMapper objectMapper;

    /**
     * @throws AiParseException если JSON не удалось разобрать
     */
    public AiFeedback parseFeedback(String json) {
        try {
            return objectMapper.readValue(json, AiFeedback.class);
        } catch (Exception e) {
            log.error("Failed to parse AI feedback", e);
            log.debug("Raw AI feedback JSON: {}", json);
            throw AiParseException.feedbackParseFailed();
        }
    }
}
