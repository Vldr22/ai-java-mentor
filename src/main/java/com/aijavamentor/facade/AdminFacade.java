package com.aijavamentor.facade;

import com.aijavamentor.domain.enums.AccessKeyStatus;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.response.AccessKeyResponse;
import com.aijavamentor.dto.response.CreatedAccessKeyResponse;
import com.aijavamentor.service.AccessKeyService;
import com.aijavamentor.service.MappingService;
import com.aijavamentor.service.QuestionPoolService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Фасад административных операций.
 */
@Component
@RequiredArgsConstructor
public class AdminFacade {

    private final QuestionPoolService questionPoolService;
    private final AccessKeyService accessKeyService;
    private final MappingService mappingService;

    /**
     * Удаляет все вопросы темы и её Redis-кэш. При следующей сессии пул перегенерируется.
     */
    public void deleteTopicQuestions(TopicName topicName) {
        questionPoolService.deleteAllByTopic(topicName);
    }

    /**
     * Создаёт ключ доступа. Сырой ключ возвращается один раз — в БД хранится только хэш.
     */
    public CreatedAccessKeyResponse createAccessKey(String description) {
        return mappingService.toCreatedAccessKeyResponse(accessKeyService.create(description));
    }

    public List<AccessKeyResponse> getAccessKeys() {
        return accessKeyService.findAll()
                .stream()
                .map(mappingService::toAccessKeyResponse)
                .toList();
    }

    public void updateAccessKeyStatus(String id, AccessKeyStatus status) {
        accessKeyService.updateStatus(id, status);
    }
}