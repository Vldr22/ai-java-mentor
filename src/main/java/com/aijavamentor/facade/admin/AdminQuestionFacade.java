package com.aijavamentor.facade.admin;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.PagedResponse;
import com.aijavamentor.dto.internal.QuestionPoolQuery;
import com.aijavamentor.dto.response.QuestionPoolResponse;
import com.aijavamentor.dto.response.QuestionPoolStatusResponse;
import com.aijavamentor.service.MappingService;
import com.aijavamentor.service.QuestionAdminService;
import com.aijavamentor.service.QuestionPoolService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Фасад административных операций с пулом вопросов.
 */
@Component
@RequiredArgsConstructor
public class AdminQuestionFacade {

    private final QuestionAdminService questionAdminService;
    private final QuestionPoolService questionPoolService;
    private final MappingService mappingService;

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
     * Удаляет вопросы пула по теме и типу контента.
     */
    public void deleteTopicQuestions(TopicName topicName, ContentType contentType) {
        questionPoolService.deleteByTopic(topicName, contentType);
    }
}
