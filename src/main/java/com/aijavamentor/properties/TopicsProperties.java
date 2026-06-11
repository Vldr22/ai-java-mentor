package com.aijavamentor.properties;

import com.aijavamentor.domain.enums.TopicName;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

/**
 * Конфигурация лимитов вопросов по темам и типам контента.
 * Хранится в topics.yml отдельно от application.yml.
 * Типы контента не равны режимам обучения:
 *   theory — вопросы для QUIZ и FLASHCARD
 *   code-review — вопросы для режима CODE_REVIEW (планируется)
 *   live-coding — задачи для режима LIVECODING (планируется)
 * Добавление нового типа: новая секция в topics.yml + новое поле здесь.
 */
@ConfigurationProperties(prefix = "app.topics")
public record TopicsProperties(
        TopicModeConfig theory,
        TopicModeConfig codeReview,
        TopicModeConfig liveCoding
) {
    /**
     * Конфигурация лимитов для одного типа контента.
     */
    public record TopicModeConfig(
            Map<String, Integer> limits,
            int defaultLimit
    ) {
        /**
         * Возвращает максимальное количество вопросов для темы.
         * Если тема не задана явно — возвращает defaultLimit.
         */
        public int getLimitForTopic(TopicName topic) {
            return limits.getOrDefault(topic.name(), defaultLimit);
        }
    }
}