package com.aijavamentor.controller.admin;

import com.aijavamentor.config.OpenApiConfig;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.dto.CommonResponse;
import com.aijavamentor.dto.response.OwnerResponse;
import com.aijavamentor.dto.response.TopicStatsResponse;
import com.aijavamentor.facade.TopicStatsFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/owners")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME)
@Tag(name = OpenApiConfig.TAG_ADMIN_OWNERS)
public class AdminOwnerController {

    private final TopicStatsFacade topicStatsFacade;

    @Operation(summary = "Список владельцев",
            description = "Только те, у кого есть статистика: USER и DEMO-гости; сам админ исключён")
    @ApiResponse(responseCode = "200", description = "Список получен")
    @GetMapping
    public CommonResponse<List<OwnerResponse>> getOwners() {
        return CommonResponse.success(topicStatsFacade.getOwners());
    }

    @Operation(summary = "Статистика владельца по темам")
    @ApiResponse(responseCode = "200", description = "Статистика получена")
    @GetMapping("/{ownerId}/stats")
    public CommonResponse<List<TopicStatsResponse>> getOwnerStats(
            @PathVariable String ownerId,
            @RequestParam ContentType contentType) {
        return CommonResponse.success(topicStatsFacade.getAllStats(ownerId, contentType));
    }

    @Operation(summary = "Очистить статистику владельца",
            description = "Удаляет статистику по темам выбранного типа контента")
    @ApiResponse(responseCode = "204", description = "Статистика очищена")
    @DeleteMapping("/{ownerId}/stats")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOwnerStats(
            @PathVariable String ownerId,
            @RequestParam ContentType contentType) {
        topicStatsFacade.deleteStats(ownerId, contentType);
    }
}