package com.aijavamentor.facade.admin;

import com.aijavamentor.domain.enums.AccessKeyStatus;
import com.aijavamentor.dto.response.AccessKeyResponse;
import com.aijavamentor.dto.response.CreatedAccessKeyResponse;
import com.aijavamentor.service.AccessKeyService;
import com.aijavamentor.service.MappingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Фасад административных операций с ключами доступа.
 */
@Component
@RequiredArgsConstructor
public class AdminAccessKeyFacade {

    private final AccessKeyService accessKeyService;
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
}