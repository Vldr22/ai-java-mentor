package com.aijavamentor.facade;

import com.aijavamentor.dto.response.ClientConfigResponse;
import com.aijavamentor.properties.ValidationProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Фасад клиентской конфигурации — параметры для фронтенда.
 */
@Component
@RequiredArgsConstructor
public class ConfigFacade {

    private final ValidationProperties validationProperties;

    public ClientConfigResponse getClientConfig() {
        return new ClientConfigResponse(validationProperties.maxAnswerLength());
    }
}
