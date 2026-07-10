package com.aijavamentor.facade.admin;

import com.aijavamentor.dto.response.AiUsageResponse;
import com.aijavamentor.service.AiUsageService;
import com.aijavamentor.service.MappingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Фасад административного отчёта о расходе на AI.
 */
@Component
@RequiredArgsConstructor
public class AdminUsageFacade {

    private final AiUsageService aiUsageService;
    private final MappingService mappingService;

    /**
     * Расход на AI за сегодня. Если сегодня AI ещё не вызывался - нулевые значения.
     */
    public AiUsageResponse getTodayUsage() {
        return mappingService.toAiUsageResponse(aiUsageService.findToday());
    }

    /**
     * Расход на AI за диапазон дат (включительно), отсортированный хронологически.
     */
    public List<AiUsageResponse> getUsageRange(LocalDate startDate, LocalDate endDate, Sort.Direction direction) {
        return aiUsageService.findRange(startDate, endDate, direction)
                .stream()
                .map(mappingService::toAiUsageResponse)
                .toList();
    }
}
