package com.aijavamentor.streaming;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Обработка результата генерации и освобождение попытки при ошибке.
 */
public record FeedbackCompletion(Function<String, Boolean> onSuccess, Consumer<Throwable> onFailure) {
}
