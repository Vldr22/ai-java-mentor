package com.aijavamentor.validation;

import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.properties.TopicsProperties;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;

/**
 * Проверяет, что секция theory в topics.yml описывает все темы {@link TopicName}.
 * Пустая секция пропускается - за неё отвечает {@code @NotNull}.
 */
public class AllTopicsConfiguredValidator implements ConstraintValidator<AllTopicsConfigured, TopicsProperties> {

    @Override
    public boolean isValid(TopicsProperties properties, ConstraintValidatorContext context) {
        TopicsProperties.TopicModeConfig theory = properties.theory();

        if (theory == null) {
            return true;
        }

        return Arrays.stream(TopicName.values()).allMatch(theory::supports);
    }
}
