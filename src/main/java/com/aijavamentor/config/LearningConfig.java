package com.aijavamentor.config;

import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.strategy.AnswerProcessor;
import com.aijavamentor.strategy.ScoreCalculator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Конфигурация стратегий и процессоров обучения.
 * Собирает все реализации {@link ScoreCalculator} и {@link AnswerProcessor}
 * в Map по режиму обучения для быстрого доступа в фасаде.
 * Добавление нового режима требует только новой реализации интерфейсов —
 * конфигурация подхватит их автоматически.
 */
@Configuration
public class LearningConfig {

    /**
     * Создаёт Map калькуляторов баллов по режиму обучения.
     *
     * @param calculators все реализации {@link ScoreCalculator} в контексте
     * @return Map режим → калькулятор
     */
    @Bean
    public Map<LearningMode, ScoreCalculator> scoreCalculatorMap(
            List<ScoreCalculator> calculators) {
        return calculators.stream()
                .collect(Collectors.toMap(ScoreCalculator::getMode, Function.identity()));
    }

    /**
     * Создаёт Map процессоров ответов по режиму обучения.
     *
     * @param processors все реализации {@link AnswerProcessor} в контексте
     * @return Map режим → процессор
     */
    @Bean
    public Map<LearningMode, AnswerProcessor> answerProcessorMap(
            List<AnswerProcessor> processors) {
        return processors.stream()
                .collect(Collectors.toMap(AnswerProcessor::getMode, Function.identity()));
    }

}
