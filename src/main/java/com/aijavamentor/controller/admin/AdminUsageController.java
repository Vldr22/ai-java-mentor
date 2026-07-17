package com.aijavamentor.controller.admin;

import com.aijavamentor.config.OpenApiConfig;
import com.aijavamentor.dto.CommonResponse;
import com.aijavamentor.dto.response.AiUsageResponse;
import com.aijavamentor.facade.admin.AdminUsageFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/ai-usage")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME)
@Tag(name = OpenApiConfig.TAG_ADMIN_USAGE)
public class AdminUsageController {

    private final AdminUsageFacade adminUsageFacade;

    @Operation(summary = "Расход на AI за сегодня",
            description = "Нулевые значения, если сегодня AI ещё не вызывался")
    @ApiResponse(responseCode = "200", description = "Расход получен")
    @GetMapping("/today")
    public CommonResponse<AiUsageResponse> getTodayUsage() {
        return CommonResponse.success(adminUsageFacade.getTodayUsage());
    }

    @Operation(summary = "Расход на AI за период",
            description = "По дням в диапазоне дат включительно, отсортировано хронологически")
    @ApiResponse(responseCode = "200", description = "Расход получен")
    @ApiResponse(responseCode = "400", description = "Начальная дата позже конечной")
    @GetMapping
    public CommonResponse<List<AiUsageResponse>> getUsageRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(required = false) Sort.Direction direction) {
        return CommonResponse.success(adminUsageFacade.getUsageRange(startDate, endDate, direction));
    }
}