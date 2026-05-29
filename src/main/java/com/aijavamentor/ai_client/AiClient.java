package com.aijavamentor.ai_client;

import java.util.List;

public interface AiClient {

    /**
     * Генерирует один вопрос по теме.
     */
    String generateQuestion(String topicName);

    /**
     * Генерирует батч вопросов по теме за один API запрос.
     *
     * @param topicName название темы
     * @param count     количество вопросов
     * @return список вопросов
     */
    List<String> generateQuestions(String topicName, int count);

    /**
     * Оценивает ответ пользователя.
     */
    String evaluateAnswer(String question, String userAnswer);

}
