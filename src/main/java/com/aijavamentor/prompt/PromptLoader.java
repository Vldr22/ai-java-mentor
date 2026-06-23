package com.aijavamentor.prompt;

import com.aijavamentor.exception.ResourceNotFoundException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.jspecify.annotations.NonNull;
import org.springframework.context.ResourceLoaderAware;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;

/**
 * Загружает промпты из файлов при старте приложения и держит их в памяти.
 * Перечень промптов задаёт {@link PromptName}; отсутствие файла валит старт (fail-fast).
 */
@Slf4j
@Component
public class PromptLoader implements ResourceLoaderAware {

    private static final String PROMPT_PATH_FORMAT = "classpath:prompts/%s.md";

    private ResourceLoader resourceLoader;
    private final Map<PromptName, String> prompts = new EnumMap<>(PromptName.class);

    @Override
    public void setResourceLoader(@NonNull ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @PostConstruct
    public void loadPrompts() {
        for (PromptName name : PromptName.values()) {
            prompts.put(name, loadFile(name));
        }
        log.debug("Loaded {} prompts", prompts.size());
    }

    /**
     * Возвращает промпт с заменёнными плейсхолдерами.
     * Промпт всегда загружен (полный перечень {@link PromptName} читается при старте).
     *
     * @param parameters плейсхолдеры для замены
     */
    public String getPrompt(PromptName name, Map<String, String> parameters) {
        return StringSubstitutor.replace(prompts.get(name), parameters);
    }

    private String loadFile(PromptName name) {
        String path = PROMPT_PATH_FORMAT.formatted(name.getFileName());
        try {
            return resourceLoader.getResource(path)
                    .getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("Failed to load prompt file: {}", path, e);
            throw ResourceNotFoundException.promptLoadFailed(path);
        }
    }
}