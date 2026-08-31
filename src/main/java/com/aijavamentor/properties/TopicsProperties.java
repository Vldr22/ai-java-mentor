package com.aijavamentor.properties;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.validation.AllTopicsConfigured;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;

/**
 * Лимиты вопросов по темам из topics.yml, раздельно по типам контента.
 * Ключи limits типизированы {@link TopicName} — опечатка в yml валит старт, а не уходит молча.
 * Список limits задаёт и поддерживаемые темы: чего в нём нет, того у этого типа не существует.
 */
@Validated
@AllTopicsConfigured
@ConfigurationProperties(prefix = "app.topics")
public record TopicsProperties(
        @NotNull @Valid TopicModeConfig theory,
        @NotNull @Valid TopicModeConfig codeReview,
        TopicModeConfig liveCoding
) {

    public TopicModeConfig configFor(ContentType contentType) {
        return switch (contentType) {
            case THEORY -> theory;
            case CODE_REVIEW -> codeReview;
        };
    }

    public record TopicModeConfig(
            @NotNull Map<TopicName, Integer> limits
    ) {
        /**
         * Темы этого типа содержимого, в порядке объявления в topics.yml.
         */
        public Set<TopicName> topics() {
            return limits.keySet();
        }

        public boolean supports(TopicName topic) {
            return limits.containsKey(topic);
        }

        /**
         * Лимит темы; пусто, если тема этому типу содержимого не задана.
         */
        public OptionalInt limitFor(TopicName topic) {
            Integer limit = limits.get(topic);

            return limit == null ? OptionalInt.empty() : OptionalInt.of(limit);
        }
    }
}
