package com.aijavamentor.client.tool;

import com.aijavamentor.domain.AiFeedback;
import com.aijavamentor.exception.AiParseException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Разбор структурного AI-фидбека: JSON инструмента в доменный {@link AiFeedback}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FeedbackParser {

    private static final String EMPTY_FEEDBACK = "";

    private final ObjectMapper objectMapper;

    /**
     * Оборванный JSON разбирается по частям: генерация упирается в потолок токенов на длинном
     * разборе, а балл и оценка идут в схеме раньше и к этому моменту уже целые.
     *
     * @throws AiParseException если не удалось прочитать даже балл
     */
    public AiFeedback parseFeedback(String json) {
        try {
            return objectMapper.readValue(json, AiFeedback.class);
        } catch (Exception e) {
            return recoverFeedback(json, e);
        }
    }

    private AiFeedback recoverFeedback(String json, Exception cause) {
        AiFeedback recovered = readCompletedFields(json);

        if (recovered == null) {
            log.error("Failed to parse AI feedback", cause);
            log.debug("Raw AI feedback JSON: {}", json);
            throw AiParseException.feedbackParseFailed();
        }

        log.warn("AI feedback truncated, recovered score and {} explanation blocks",
                recovered.explanation().size());
        return recovered;
    }

    /**
     * Незавершённое поле пропадает целиком - Jackson отдаёт значение только когда дочитал
     * его до конца. Без балла восстанавливать нечего.
     */
    private AiFeedback readCompletedFields(String json) {
        RecoveredFeedback recovered = new RecoveredFeedback();

        try (JsonParser parser = objectMapper.getFactory().createParser(json)) {
            readFields(parser, recovered);
        } catch (Exception e) {
            log.debug("AI feedback JSON ended mid-value", e);
        }

        return recovered.hasScore() ? recovered.toFeedback() : null;
    }

    private void readFields(JsonParser parser, RecoveredFeedback recovered) throws IOException {
        if (parser.nextToken() != JsonToken.START_OBJECT) {
            return;
        }

        while (parser.nextToken() == JsonToken.FIELD_NAME) {
            String field = parser.currentName();
            parser.nextToken();

            switch (field) {
                case FeedbackTool.FIELD_SCORE -> recovered.score = parser.getIntValue();
                case FeedbackTool.FIELD_FEEDBACK -> recovered.feedback = parser.getText();
                case FeedbackTool.FIELD_EXPLANATION -> readBlocks(parser, recovered.explanation);
                default -> parser.skipChildren();
            }
        }
    }

    private void readBlocks(JsonParser parser, List<AiFeedback.ExplanationBlock> explanation) throws IOException {
        while (parser.nextToken() == JsonToken.START_OBJECT) {
            explanation.add(objectMapper.readValue(parser, AiFeedback.ExplanationBlock.class));
        }
    }

    private static final class RecoveredFeedback {

        private final List<AiFeedback.ExplanationBlock> explanation = new ArrayList<>();
        private Integer score;
        private String feedback;

        private boolean hasScore() {
            return score != null;
        }

        private AiFeedback toFeedback() {
            return new AiFeedback(score, feedback == null ? EMPTY_FEEDBACK : feedback, explanation);
        }
    }
}
