package com.aijavamentor.controller;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.CommonResponse;
import com.aijavamentor.dto.response.TopicStatsResponse;
import com.aijavamentor.facade.TopicStatsFacade;
import com.aijavamentor.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/topics")
@Tag(name = "Topics", description = "Статистика по темам обучения")
public class TopicStatsController {

    private final TopicStatsFacade topicStatsFacade;

    // ======== ALL STATS ========
    @Operation(summary = "Получить статистику по всем темам",
            description = "Возвращает список статистики по всем темам у которых есть данные.")
    @ApiResponse(responseCode = "200", description = "Статистика получена")
    @GetMapping("/stats")
    public CommonResponse<List<TopicStatsResponse>> getAllStats(
            @RequestParam ContentType contentType,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return CommonResponse.success(topicStatsFacade.getAllStats(user.ownerId(), contentType));
    }

    // ======== STATS ========
    @Operation(summary = "Получить статистику по теме",
            description = "Возвращает общую статистику: количество сессий, вопросов и средний балл.")
    @ApiResponse(responseCode = "200", description = "Статистика получена")
    @ApiResponse(responseCode = "404", description = "Статистика по теме не найдена")
    @GetMapping("/{topicName}/stats")
    public CommonResponse<TopicStatsResponse> getStats(
            @PathVariable TopicName topicName,
            @RequestParam ContentType contentType,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return CommonResponse.success(topicStatsFacade.getStats(user.ownerId(), topicName, contentType));
    }
}
