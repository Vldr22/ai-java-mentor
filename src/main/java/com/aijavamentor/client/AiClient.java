package com.aijavamentor.client;

import com.aijavamentor.domain.enums.ContentType;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Интерфейс AI клиента для взаимодействия с языковыми моделями.
 * Поддерживает генерацию вопросов и стриминговую генерацию фидбека по ответам.
 */
public interface AiClient {

    List<String> generateQuestions(String topicName, ContentType contentType, int count);

    /**
     * Стримит структурный фидбек по ответу. Каждый кусок частичного JSON структурного
     * вывода отдаётся в {@code onChunk} по мере генерации; доставка (SSE и пр.) — забота
     * вызывающего. Возвращает future с полным накопленным JSON по завершении стрима.
     */
    CompletableFuture<String> generateFeedbackStream(AiFeedbackRequest request, Consumer<String> onChunk);
}