package com.aijavamentor.facade;

import com.aijavamentor.domain.enums.AccessKeyStatus;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.PagedResponse;
import com.aijavamentor.dto.response.AccessKeyResponse;
import com.aijavamentor.dto.response.CreatedAccessKeyResponse;
import com.aijavamentor.dto.response.QuestionPoolResponse;
import com.aijavamentor.properties.PaginationProperties;
import com.aijavamentor.service.AccessKeyService;
import com.aijavamentor.service.MappingService;
import com.aijavamentor.service.QuestionPoolService;
import com.aijavamentor.utils.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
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
    private final PaginationProperties paginationProperties;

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

    /**
     * Постраничный просмотр пула вопросов темы по типу контента.
     */
    public PagedResponse<QuestionPoolResponse> getPoolQuestions(TopicName topicName, ContentType contentType,
                                                                Integer page, Integer size) {
        Pageable pageable = PaginationUtils.toPageable(
                page, size, paginationProperties.defaultPageSize(), paginationProperties.maxPageSize());
        return PagedResponse.from(
                questionPoolService.findQuestions(topicName, contentType, pageable)
                        .map(mappingService::toQuestionPoolResponse));
    }

    /**
     * Удаляет вопросы пула по теме и типу контента.
     */
    public void deleteTopicQuestions(TopicName topicName, ContentType contentType) {
        questionPoolService.deleteByTopic(topicName, contentType);
    }
}