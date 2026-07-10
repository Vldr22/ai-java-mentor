package com.aijavamentor.controller.admin;

import com.aijavamentor.dto.CommonResponse;
import com.aijavamentor.dto.response.AiUsageResponse;
import com.aijavamentor.facade.admin.AdminUsageFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/ai-usage")
@Tag(name = "Admin: расход на AI", description = "Отчёт о расходе на AI за день и период")
public class AdminUsageController {

    private final AdminUsageFacade adminUsageFacade;

    @Operation(summary = "Расход на AI за сегодня",
            description = "Токены и стоимость за текущий день. Нулевые значения, если AI ещё не вызывался.")
    @ApiResponse(responseCode = "200", description = "Расход получен")
    @GetMapping("/today")
    public CommonResponse<AiUsageResponse> getTodayUsage() {
        return CommonResponse.success(adminUsageFacade.getTodayUsage());
    }

    @Operation(summary = "Расход на AI за период",
            description = "Токены и стоимость по дням в диапазоне дат (включительно), отсортировано хронологически.")
    @ApiResponse(responseCode = "200", description = "Расход получен")
    @GetMapping
    public CommonResponse<List<AiUsageResponse>> getUsageRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(required = false) Sort.Direction direction) {
        return CommonResponse.success(adminUsageFacade.getUsageRange(startDate, endDate, direction));
    }
}