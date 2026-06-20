package com.aijavamentor.config;

import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.strategy.LearningModeStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Собирает реализации {@link LearningModeStrategy} в Map по режиму —
 * новый режим подхватывается автоматически.
 */
@Configuration
public class LearningConfig {

    @Bean
    public Map<LearningMode, LearningModeStrategy<?>> learningStrategies(List<LearningModeStrategy<?>> strategies) {
        return strategies.stream()
                .collect(Collectors.toMap(LearningModeStrategy::mode, Function.identity()));
    }
}
