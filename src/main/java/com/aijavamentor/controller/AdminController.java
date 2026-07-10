package com.aijavamentor.controller;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.QuestionSortBy;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.CommonResponse;
import com.aijavamentor.dto.PagedResponse;
import com.aijavamentor.dto.internal.QuestionPoolQuery;
import com.aijavamentor.dto.request.CreateAccessKeyRequest;
import com.aijavamentor.dto.request.UpdateAccessKeyStatusRequest;
import com.aijavamentor.dto.response.AccessKeyResponse;
import com.aijavamentor.dto.response.AiUsageResponse;
import com.aijavamentor.dto.response.CreatedAccessKeyResponse;
import com.aijavamentor.dto.response.OwnerResponse;
import com.aijavamentor.dto.response.QuestionPoolResponse;
import com.aijavamentor.dto.response.QuestionPoolStatusResponse;
import com.aijavamentor.dto.response.TopicStatsResponse;
import com.aijavamentor.facade.AdminFacade;
import com.aijavamentor.facade.TopicStatsFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin")
@Tag(name = "Admin", description = "Административные операции")
public class AdminController {

    private final AdminFacade adminFacade;
    private final TopicStatsFacade topicStatsFacade;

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

    @Operation(
            summary = "Удалить вопросы темы по типу контента",
            description = "Удаляет вопросы выбранного типа из MongoDB и инвалидирует Redis-рейтинг. " +
                    "При следующей сессии вопросы будут перегенерированы.")
    @ApiResponse(responseCode = "204", description = "Вопросы удалены")
    @ApiResponse(responseCode = "400", description = "Неизвестная тема или тип контента")
    @DeleteMapping("/topics/{topicName}/questions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTopicQuestions(
            @PathVariable TopicName topicName,
            @RequestParam ContentType contentType) {
        adminFacade.deleteTopicQuestions(topicName, contentType);
    }

    @Operation(summary = "Просмотр пула вопросов темы",
            description = "Постраничный список вопросов выбранного типа: содержимое, частота использования, лучший балл. " +
                    "Поддерживает поиск по содержимому и сортировку.")
    @ApiResponse(responseCode = "200", description = "Список получен")
    @GetMapping("/topics/{topicName}/questions")
    public CommonResponse<PagedResponse<QuestionPoolResponse>> getPoolQuestions(
            @PathVariable TopicName topicName,
            @RequestParam ContentType contentType,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) QuestionSortBy sortBy,
            @RequestParam(required = false) Sort.Direction direction,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return CommonResponse.success(adminFacade.getPoolQuestions(
                new QuestionPoolQuery(topicName, contentType, search, sortBy, direction, page, size)));
    }

    @Operation(summary = "Расход на AI за сегодня",
            description = "Токены и стоимость за текущий день. Нулевые значения, если AI ещё не вызывался.")
    @ApiResponse(responseCode = "200", description = "Расход получен")
    @GetMapping("/ai-usage/today")
    public CommonResponse<AiUsageResponse> getTodayUsage() {
        return CommonResponse.success(adminFacade.getTodayUsage());
    }

    @Operation(summary = "Расход на AI за период",
            description = "Токены и стоимость по дням в диапазоне дат (включительно), отсортировано хронологически.")
    @ApiResponse(responseCode = "200", description = "Расход получен")
    @GetMapping("/ai-usage")
    public CommonResponse<List<AiUsageResponse>> getUsageRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(required = false) Sort.Direction direction) {
        return CommonResponse.success(adminFacade.getUsageRange(startDate, endDate, direction));
    }

    @Operation(summary = "Обзор пула вопросов по темам",
            description = "По каждой паре тема + тип контента: сколько вопросов накоплено против лимита.")
    @ApiResponse(responseCode = "200", description = "Обзор получен")
    @GetMapping("/questions/pool-status")
    public CommonResponse<List<QuestionPoolStatusResponse>> getPoolStatus() {
        return CommonResponse.success(adminFacade.getPoolStatus());
    }

    @Operation(summary = "Вопрос по id",
            description = "Полные данные вопроса: содержимое, частота использования, лучший балл и ответ.")
    @ApiResponse(responseCode = "200", description = "Вопрос получен")
    @ApiResponse(responseCode = "404", description = "Вопрос не найден")
    @GetMapping("/questions/{id}")
    public CommonResponse<QuestionPoolResponse> getQuestion(@PathVariable String id) {
        return CommonResponse.success(adminFacade.getQuestion(id));
    }

    @Operation(summary = "Удалить вопрос",
            description = "Удаляет вопрос из MongoDB, кэша и рейтинга по id.")
    @ApiResponse(responseCode = "204", description = "Вопрос удалён")
    @ApiResponse(responseCode = "404", description = "Вопрос не найден")
    @DeleteMapping("/questions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuestion(@PathVariable String id) {
        adminFacade.deleteQuestion(id);
    }

    @Operation(summary = "Список владельцев",
            description = "Владельцы со статистикой: USER (по id ключа) и DEMO-гости. Сам админ исключён.")
    @ApiResponse(responseCode = "200", description = "Список получен")
    @GetMapping("/owners")
    public CommonResponse<List<OwnerResponse>> getOwners() {
        return CommonResponse.success(topicStatsFacade.getOwners());
    }

    @Operation(summary = "Статистика владельца",
            description = "Статистика по темам для указанного владельца: USER по id ключа или DEMO для демо-бакета.")
    @ApiResponse(responseCode = "200", description = "Статистика получена")
    @GetMapping("/owners/{ownerId}/stats")
    public CommonResponse<List<TopicStatsResponse>> getOwnerStats(
            @PathVariable String ownerId,
            @RequestParam ContentType contentType) {
        return CommonResponse.success(topicStatsFacade.getAllStats(ownerId, contentType));
    }

    @Operation(summary = "Очистить статистику владельца",
            description = "Удаляет статистику по темам выбранного типа для указанного владельца (USER, DEMO или ADMIN).")
    @ApiResponse(responseCode = "204", description = "Статистика очищена")
    @DeleteMapping("/owners/{ownerId}/stats")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOwnerStats(
            @PathVariable String ownerId,
            @RequestParam ContentType contentType) {
        topicStatsFacade.deleteStats(ownerId, contentType);
    }
}