package com.aijavamentor.facade;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.domain.enums.UserRole;
import com.aijavamentor.dto.response.OwnerResponse;
import com.aijavamentor.dto.response.TopicStatsResponse;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.service.MappingService;
import com.aijavamentor.service.TopicStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Фасад статистики по темам.
 */
@Component
@RequiredArgsConstructor
public class TopicStatsFacade {

    private final TopicStatsService topicStatsService;
    private final MappingService mappingService;

    public List<TopicStatsResponse> getAllStats(String ownerId, ContentType contentType) {
        return topicStatsService.getAllStats(ownerId, contentType)
                .stream()
                .map(mappingService::toTopicStatsResponse)
                .toList();
    }

    public TopicStatsResponse getStats(String ownerId, TopicName topicName, ContentType contentType) {
        return topicStatsService.getStats(ownerId, topicName, contentType)
                .map(mappingService::toTopicStatsResponse)
                .orElseThrow(() -> ResourceNotFoundException.topicStatsByName(topicName.name()));
    }

    public void deleteStats(String ownerId, ContentType contentType) {
        topicStatsService.deleteStats(ownerId, contentType);
    }

    /**
     * Владельцы, у которых есть статистика, с ролью по id. ADMIN исключён - это данные самого админа.
     */
    public List<OwnerResponse> getOwners() {
        return topicStatsService.findDistinctOwnerIds()
                .stream()
                .map(mappingService::toOwnerResponse)
                .filter(owner -> owner.role() != UserRole.ADMIN)
                .toList();
    }
}
