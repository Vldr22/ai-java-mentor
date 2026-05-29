package com.aijavamentor.ai_client;

import lombok.experimental.UtilityClass;

/**
 * Утилита для очистки ответов AI от markdown разметки.
 */
@UtilityClass
public class AiResponseParser {

    /**
     * Убирает markdown блоки из ответа AI.
     */
    public String cleanMarkdown(String response) {
        return response
                .replaceAll("(?s)```json\\s*", "")
                .replaceAll("(?s)```\\s*", "")
                .trim();
    }
}
