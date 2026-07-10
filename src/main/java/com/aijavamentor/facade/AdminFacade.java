package com.aijavamentor.facade;

import com.aijavamentor.domain.enums.AccessKeyStatus;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.PagedResponse;
import com.aijavamentor.dto.internal.QuestionPoolQuery;
import com.aijavamentor.dto.response.AccessKeyResponse;
import com.aijavamentor.dto.response.AiUsageResponse;
import com.aijavamentor.dto.response.CreatedAccessKeyResponse;
import com.aijavamentor.dto.response.QuestionPoolResponse;
import com.aijavamentor.dto.response.QuestionPoolStatusResponse;
import com.aijavamentor.service.AccessKeyService;
import com.aijavamentor.service.AiUsageService;
import com.aijavamentor.service.MappingService;
import com.aijavamentor.service.QuestionAdminService;
import com.aijavamentor.service.QuestionPoolService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Фасад административных операций.
 */
@Component
@RequiredArgsConstructor
public class AdminFacade {

    private final QuestionPoolService questionPoolService;
    private final QuestionAdminService questionAdminService;
    private final AccessKeyService accessKeyService;
    private final AiUsageService aiUsageService;
    private final MappingService mappingService;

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
     * Поддерживает опциональный поиск по содержимому и сортировку.
     */
    public PagedResponse<QuestionPoolResponse> getPoolQuestions(QuestionPoolQuery query) {
        return PagedResponse.from(
                questionAdminService.findQuestions(query)
                        .map(mappingService::toQuestionPoolResponse));
    }

    /**
     * Удаляет вопросы пула по теме и типу контента.
     */
    public void deleteTopicQuestions(TopicName topicName, ContentType contentType) {
        questionPoolService.deleteByTopic(topicName, contentType);
    }

    /**
     * Обзор пула по всем темам и типам контента: накоплено против лимита.
     */
    public List<QuestionPoolStatusResponse> getPoolStatus() {
        return questionAdminService.getPoolStatus()
                .stream()
                .map(mappingService::toQuestionPoolStatusResponse)
                .toList();
    }

    /**
     * Вопрос по id.
     */
    public QuestionPoolResponse getQuestion(String questionId) {
        return mappingService.toQuestionPoolResponse(questionAdminService.getById(questionId));
    }

    /**
     * Удаляет вопрос по id.
     */
    public void deleteQuestion(String questionId) {
        questionAdminService.deleteById(questionId);
    }

    /**
     * Расход на AI за сегодня. Если сегодня AI ещё не вызывался - нулевые значения.
     */
    public AiUsageResponse getTodayUsage() {
        return mappingService.toAiUsageResponse(aiUsageService.findToday());
    }

    /**
     * Расход на AI за диапазон дат (включительно), отсортированный хронологически.
     */
    public List<AiUsageResponse> getUsageRange(LocalDate startDate, LocalDate endDate, Sort.Direction direction) {
        return aiUsageService.findRange(startDate, endDate, direction)
                .stream()
                .map(mappingService::toAiUsageResponse)
                .toList();
    }
}