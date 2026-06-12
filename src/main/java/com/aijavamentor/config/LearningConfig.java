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
 * Конфигурация стратегий обучения.
 * Собирает все реализации {@link LearningModeStrategy} в Map по режиму обучения,
 * чтобы фасад мог выбрать нужную стратегию по режиму запроса. Добавление нового
 * режима требует только новой реализации — конфигурация подхватит её автоматически.
 */
@Configuration
public class LearningConfig {

    /**
     * Создаёт Map стратегий по режиму обучения.
     *
     * @param strategies все реализации {@link LearningModeStrategy} в контексте
     * @return Map режим → стратегия
     */
    @Bean
    public Map<LearningMode, LearningModeStrategy<?>> learningStrategies(List<LearningModeStrategy<?>> strategies) {
        return strategies.stream()
                .collect(Collectors.toMap(LearningModeStrategy::mode, Function.identity()));
    }
}
