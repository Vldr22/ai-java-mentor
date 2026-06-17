package com.aijavamentor.facade;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.dto.response.TopicStatsResponse;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.service.MappingService;
import com.aijavamentor.service.TopicStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Фасад для статистики по темам обучения.
 * Единая точка входа для контроллеров.
 */
@Component
@RequiredArgsConstructor
public class TopicStatsFacade {

    private final TopicStatsService topicStatsService;
    private final MappingService mappingService;

    public List<TopicStatsResponse> getAllStats(ContentType contentType) {
        return topicStatsService.getAllStats(contentType)
                .stream()
                .map(mappingService::toTopicStatsResponse)
                .toList();
    }

    /**
     * Возвращает статистику по теме.
     *
     * @param topicName название темы
     * @return статистика по теме
     * @throws ResourceNotFoundException если статистика по теме не найдена
     */
    public TopicStatsResponse getStats(String topicName, ContentType contentType) {
        return topicStatsService.getStats(topicName, contentType)
                .map(mappingService::toTopicStatsResponse)
                .orElseThrow(() -> ResourceNotFoundException.topicStatsByName(topicName));
    }
}
