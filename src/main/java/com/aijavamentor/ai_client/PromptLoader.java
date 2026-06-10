package com.aijavamentor.ai_client;

import com.aijavamentor.exception.ResourceNotFoundException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.context.ResourceLoaderAware;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Загружает промпты из файлов при старте приложения.
 * Кэширует их в памяти для быстрого доступа.
 * Поддерживает все режимы обучения: QUIZ, LIVECODING (планируется).
 */
@Slf4j
@Component
public class PromptLoader implements ResourceLoaderAware {

    private static final String PROMPTS_PATH = "classpath:prompts/";
    private static final String PROMPTS_EXTENSION = ".md";

    // QUIZ
    public static final String SYSTEM_PROMPT_QUIZ = "system-prompt-quiz";
    public static final String EVALUATE_ANSWER_QUIZ = "evaluate-answer-quiz";
    public static final String GENERATE_QUESTION_QUIZ = "generate-question-quiz";

    private ResourceLoader resourceLoader;
    private final Map<String, String> prompts = new ConcurrentHashMap<>();

    @Override
    public void setResourceLoader(@NonNull ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @PostConstruct
    public void loadPrompts() {
        prompts.put(SYSTEM_PROMPT_QUIZ, loadFile(SYSTEM_PROMPT_QUIZ));
        prompts.put(EVALUATE_ANSWER_QUIZ, loadFile(EVALUATE_ANSWER_QUIZ));
        prompts.put(GENERATE_QUESTION_QUIZ, loadFile(GENERATE_QUESTION_QUIZ));
        log.debug("Loaded {} prompts", prompts.size());
    }

    /**
     * Возвращает промпт по имени с заменёнными плейсхолдерами.
     *
     * @param name       имя промпта
     * @param parameters плейсхолдеры для замены
     * @return готовый промпт
     */
    public String getPrompt(String name, Map<String, String> parameters) {
        String template = prompts.get(name);
        if (template == null) {
            throw ResourceNotFoundException.promptByName(name);
        }
        String result = template;
        for (Map.Entry<String, String> entry : parameters.entrySet()) {
            result = result.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return result;
    }

    private String loadFile(String name) {
        String path = PROMPTS_PATH + name + PROMPTS_EXTENSION;
        try {
            return resourceLoader.getResource(path)
                    .getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("Failed to load prompt file: {}", path, e);
            throw ResourceNotFoundException.promptLoadFailed(path);
        }
    }
}