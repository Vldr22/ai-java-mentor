package com.aijavamentor.facade;

import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.service.QuestionPoolService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Фасад административных операций.
 */
@Component
@RequiredArgsConstructor
public class AdminFacade {

    private final QuestionPoolService questionPoolService;

    /**
     * Удаляет все вопросы темы и её Redis-кэш. При следующей сессии пул перегенерируется.
     */
    public void deleteTopicQuestions(TopicName topicName) {
        questionPoolService.deleteAllByTopic(topicName);
    }
}