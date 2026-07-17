package com.aijavamentor.controller.admin;

import com.aijavamentor.config.OpenApiConfig;
import com.aijavamentor.dto.CommonResponse;
import com.aijavamentor.dto.request.CreateAccessKeyRequest;
import com.aijavamentor.dto.request.UpdateAccessKeyStatusRequest;
import com.aijavamentor.dto.response.AccessKeyResponse;
import com.aijavamentor.dto.response.CreatedAccessKeyResponse;
import com.aijavamentor.facade.admin.AdminAccessKeyFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/access-keys")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME)
@Tag(name = OpenApiConfig.TAG_ADMIN_ACCESS_KEYS)
public class AdminAccessKeyController {

    private final AdminAccessKeyFacade adminAccessKeyFacade;

    @Operation(summary = "Создать ключ доступа",
            description = "Ключ для роли USER; сырое значение возвращается один раз, в БД только хэш")
    @ApiResponse(responseCode = "201", description = "Ключ создан")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommonResponse<CreatedAccessKeyResponse> createAccessKey(
            @Valid @RequestBody CreateAccessKeyRequest request) {
        return CommonResponse.success(adminAccessKeyFacade.createAccessKey(request.description()));
    }

    @Operation(summary = "Список ключей доступа",
            description = "Без хэшей и сырых значений")
    @ApiResponse(responseCode = "200", description = "Список получен")
    @GetMapping
    public CommonResponse<List<AccessKeyResponse>> getAccessKeys() {
        return CommonResponse.success(adminAccessKeyFacade.getAccessKeys());
    }

    @Operation(summary = "Изменить статус ключа",
            description = "Отзыв (INACTIVE) сразу инвалидирует выданный токен; данные владельца сохраняются")
    @ApiResponse(responseCode = "204", description = "Статус изменён")
    @ApiResponse(responseCode = "404", description = "Ключ не найден")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateAccessKeyStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateAccessKeyStatusRequest request) {
        adminAccessKeyFacade.updateAccessKeyStatus(id, request.status());
    }
}