package com.aijavamentor.facade;

import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.service.QuestionGenerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Фасад для административных операций.
 * Единая точка входа для AdminController.
 * Координирует сервисы — не содержит бизнес-логики.
 */
@Component
@RequiredArgsConstructor
public class AdminFacade {

    private final QuestionGenerationService questionGenerationService;

    /**
     * Удаляет все вопросы по теме и инвалидирует Redis кэш.
     * При следующей сессии вопросы будут перегенерированы.
     *
     * @param topicName тема для очистки
     */
    public void deleteTopicQuestions(TopicName topicName) {
        questionGenerationService.deleteAllByTopic(topicName);
    }
}