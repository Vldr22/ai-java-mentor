package com.aijavamentor.controller;

import com.aijavamentor.dto.CommonResponse;
import com.aijavamentor.dto.response.ClientConfigResponse;
import com.aijavamentor.facade.ConfigFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/config")
@Tag(name = "Config", description = "Клиентская конфигурация")
public class ConfigController {

    private final ConfigFacade configFacade;

    @Operation(summary = "Получить клиентскую конфигурацию",
            description = "Лимиты и параметры, нужные фронтенду (например лимит длины ответа).")
    @ApiResponse(responseCode = "200", description = "Конфигурация получена")
    @GetMapping
    public CommonResponse<ClientConfigResponse> getClientConfig() {
        return CommonResponse.success(configFacade.getClientConfig());
    }
}
