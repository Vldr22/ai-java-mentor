package com.aijavamentor.facade;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.dto.response.ClientConfigResponse;
import com.aijavamentor.dto.response.SessionLimitResponse;
import com.aijavamentor.properties.SessionLengthProperties;
import com.aijavamentor.properties.ValidationProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * Фасад клиентской конфигурации — параметры для фронтенда.
 */
@Component
@RequiredArgsConstructor
public class ConfigFacade {

    private final ValidationProperties validationProperties;
    private final SessionLengthProperties sessionLengthProperties;

    public ClientConfigResponse getClientConfig() {
        return new ClientConfigResponse(validationProperties.maxAnswerLength(), buildSessionLimits());
    }

    /**
     * Разворачивает лимиты в плоский список по всем сочетаниям длины сессии и типа контента.
     * Обход значений enum вместо перечисления вручную: новый тип контента попадает в ответ
     * без правки этого метода.
     */
    private List<SessionLimitResponse> buildSessionLimits() {
        return Arrays.stream(SessionLength.values())
                .flatMap(length -> Arrays.stream(ContentType.values())
                        .map(contentType -> new SessionLimitResponse(
                                length,
                                contentType,
                                sessionLengthProperties.maxQuestions(length, contentType))))
                .toList();
    }
}
