package com.aijavamentor.controller;

import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.CommonResponse;
import com.aijavamentor.dto.request.CreateAccessKeyRequest;
import com.aijavamentor.dto.request.UpdateAccessKeyStatusRequest;
import com.aijavamentor.dto.response.AccessKeyResponse;
import com.aijavamentor.dto.response.CreatedAccessKeyResponse;
import com.aijavamentor.facade.AdminFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin")
@Tag(name = "Admin", description = "Административные операции")
public class AdminController {

    private final AdminFacade adminFacade;

    @Operation(
            summary = "Удалить все вопросы по теме",
            description = "Удаляет вопросы из MongoDB и инвалидирует Redis кэш. " +
                    "При следующей сессии вопросы будут перегенерированы.")
    @ApiResponse(responseCode = "204", description = "Вопросы удалены")
    @ApiResponse(responseCode = "400", description = "Неизвестная тема")
    @DeleteMapping("/topics/{topicName}/questions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTopicQuestions(@PathVariable TopicName topicName) {
        adminFacade.deleteTopicQuestions(topicName);
    }

    @Operation(summary = "Создать ключ доступа",
            description = "Генерирует ключ для роли USER. Сырой ключ возвращается один раз")
    @ApiResponse(responseCode = "201", description = "Ключ создан")
    @PostMapping("/access-keys")
    @ResponseStatus(HttpStatus.CREATED)
    public CommonResponse<CreatedAccessKeyResponse> createAccessKey(
            @Valid @RequestBody CreateAccessKeyRequest request) {
        return CommonResponse.success(adminFacade.createAccessKey(request.description()));
    }

    @Operation(summary = "Список ключей доступа",
            description = "Возвращает ключи без хэшей и сырых значений.")
    @ApiResponse(responseCode = "200", description = "Список получен")
    @GetMapping("/access-keys")
    public CommonResponse<List<AccessKeyResponse>> getAccessKeys() {
        return CommonResponse.success(adminFacade.getAccessKeys());
    }

    @Operation(summary = "Изменить статус ключа",
            description = "Отзыв (INACTIVE) или реактивация (ACTIVE). Документ не удаляется — данные владельца сохраняются.")
    @ApiResponse(responseCode = "204", description = "Статус изменён")
    @ApiResponse(responseCode = "404", description = "Ключ не найден")
    @PatchMapping("/access-keys/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateAccessKeyStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateAccessKeyStatusRequest request) {
        adminFacade.updateAccessKeyStatus(id, request.status());
    }
}