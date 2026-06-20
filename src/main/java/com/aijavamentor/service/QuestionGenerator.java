package com.aijavamentor.service;

import com.aijavamentor.ai_client.AiClient;
import com.aijavamentor.ai_client.AiResponseParser;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Генерация вопросов через AI: запрос к модели, парсинг ответа, сборка Question.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionGenerator {

    private final AiClient aiClient;
    private final AiResponseParser aiResponseParser;

    /**
     * Генерирует {@code size} вопросов по теме и типу контента (без сохранения).
     */
    public List<Question> generate(TopicName topicName, ContentType contentType, int size) {
        log.debug("Generating batch of {} questions for topic: {}, contentType: {}", size, topicName, contentType);

        List<String> contents = aiResponseParser.parseQuestions(
                aiClient.generateQuestions(topicName.name(), contentType, size));

        return contents.stream()
                .map(content -> buildQuestion(topicName, contentType, content))
                .toList();
    }

    private Question buildQuestion(TopicName topicName, ContentType contentType, String content) {
        return Question.builder()
                .topicName(topicName.name())
                .contentType(contentType)
                .content(content)
                .usedCount(0)
                .createdAt(LocalDateTime.now())
                .build();
    }
}