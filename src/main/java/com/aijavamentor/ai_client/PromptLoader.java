package com.aijavamentor.ai_client;

import com.aijavamentor.exception.ResourceNotFoundException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Загружает промпты из файлов при старте приложения.
 * Кэширует их в памяти для быстрого доступа.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PromptLoader {

    private static final String PROMPTS_PATH = "classpath:prompts/";
    private static final String PROMPTS_EXTENSION = ".txt";
    public static final String GENERATE_QUESTION = "generate-question";
    public static final String EVALUATE_ANSWER = "evaluate-answer";
    public static final String SYSTEM_PROMPT = "system-prompt";

    private final ApplicationContext applicationContext;
    private final Map<String, String> prompts = new ConcurrentHashMap<>();

    @PostConstruct
    public void loadPrompts() {
        prompts.put(SYSTEM_PROMPT, loadFile(SYSTEM_PROMPT));
        prompts.put(GENERATE_QUESTION, loadFile(GENERATE_QUESTION));
        prompts.put(EVALUATE_ANSWER, loadFile(EVALUATE_ANSWER));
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
        String path = String.format("%s%s%s", PROMPTS_PATH, name, PROMPTS_EXTENSION);
        try {
            return applicationContext.getResource(path)
                    .getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("Failed to load prompt file: {}", path, e);
            throw ResourceNotFoundException.promptLoadFailed(path);
        }
    }
}


