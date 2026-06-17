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
 * Поддерживает все режимы обучения: QUIZ, CODE_REVIEW, LIVECODING (планируется).
 */
@Slf4j
@Component
public class PromptLoader implements ResourceLoaderAware {

    private static final String PROMPTS_PATH = "classpath:prompts/";
    private static final String PROMPTS_EXTENSION = ".md";

    // QUIZ
    public static final String SYSTEM_PROMPT_QUIZ = "system-prompt-quiz";
    public static final String FEEDBACK_QUIZ = "feedback-quiz";
    public static final String GENERATE_QUESTION_QUIZ = "generate-question-quiz";

    // CODE_REVIEW
    public static final String SYSTEM_PROMPT_CODE_REVIEW = "system-prompt-code-review";
    public static final String FEEDBACK_CODE_REVIEW = "feedback-code-review";
    public static final String GENERATE_QUESTION_CODE_REVIEW = "generate-question-code-review";

    private ResourceLoader resourceLoader;
    private final Map<String, String> prompts = new ConcurrentHashMap<>();

    @Override
    public void setResourceLoader(@NonNull ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @PostConstruct
    public void loadPrompts() {
        prompts.put(SYSTEM_PROMPT_QUIZ, loadFile(SYSTEM_PROMPT_QUIZ));
        prompts.put(FEEDBACK_QUIZ, loadFile(FEEDBACK_QUIZ));
        prompts.put(GENERATE_QUESTION_QUIZ, loadFile(GENERATE_QUESTION_QUIZ));
        prompts.put(SYSTEM_PROMPT_CODE_REVIEW, loadFile(SYSTEM_PROMPT_CODE_REVIEW));
        prompts.put(FEEDBACK_CODE_REVIEW, loadFile(FEEDBACK_CODE_REVIEW));
        prompts.put(GENERATE_QUESTION_CODE_REVIEW, loadFile(GENERATE_QUESTION_CODE_REVIEW));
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