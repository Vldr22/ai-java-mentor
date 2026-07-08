package com.aijavamentor.properties;

import com.aijavamentor.domain.enums.TopicName;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.Map;

/**
 * Лимиты вопросов по темам из topics.yml, раздельно по типам контента.
 * Ключи limits типизированы {@link TopicName} — опечатка в yml валит старт, а не уходит молча
 * в defaultLimit. Новый тип контента: секция в topics.yml + поле здесь.
 */
@Validated
@ConfigurationProperties(prefix = "app.topics")
public record TopicsProperties(
        @NotNull @Valid TopicModeConfig theory,
        @NotNull @Valid TopicModeConfig codeReview,
        TopicModeConfig liveCoding
) {
    public record TopicModeConfig(
            @NotNull Map<TopicName, Integer> limits,
            int defaultLimit
    ) {
        public int getLimitForTopic(TopicName topic) {
            return limits.getOrDefault(topic, defaultLimit);
        }
    }
}