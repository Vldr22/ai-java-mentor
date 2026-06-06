package com.aijavamentor.controller;

import com.aijavamentor.dto.CommonResponse;
import com.aijavamentor.dto.response.TopicStatsResponse;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.service.MappingService;
import com.aijavamentor.service.TopicStatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Контроллер для получения статистики по темам.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/topics")
@Tag(name = "Topics", description = "Статистика по темам обучения")
public class TopicStatsController {

    private final TopicStatsService topicStatsService;
    private final MappingService mappingService;

    // ======== ALL STATS ========
    @Operation(summary = "Получить статистику по всем темам",
            description = "Возвращает список статистики по всем темам у которых есть данные.")
    @ApiResponse(responseCode = "200", description = "Статистика получена")
    @GetMapping("/stats")
    public CommonResponse<List<TopicStatsResponse>> getAllStats() {
        List<TopicStatsResponse> stats = topicStatsService.getAllStats()
                .stream()
                .map(mappingService::toTopicStatsResponse)
                .toList();
        return CommonResponse.success(stats);
    }

    // ======== STATS ========
    @Operation(summary = "Получить статистику по теме",
            description = "Возвращает общую статистику: количество сессий, вопросов и средний балл.")
    @ApiResponse(responseCode = "200", description = "Статистика получена")
    @ApiResponse(responseCode = "404", description = "Статистика по теме не найдена")
    @GetMapping("/{topicName}/stats")
    public CommonResponse<TopicStatsResponse> getStats(@PathVariable String topicName) {
        TopicStatsResponse stats = topicStatsService.getStats(topicName)
                .map(mappingService::toTopicStatsResponse)
                .orElseThrow(() -> ResourceNotFoundException.topicStatsByName(topicName));
        return CommonResponse.success(stats);
    }
}
