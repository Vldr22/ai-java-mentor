package com.aijavamentor.controller;

import com.aijavamentor.config.OpenApiConfig;
import com.aijavamentor.dto.CommonResponse;
import com.aijavamentor.dto.internal.RequesterContext;
import com.aijavamentor.dto.request.StartSessionRequest;
import com.aijavamentor.dto.response.QuestionResponse;
import com.aijavamentor.dto.response.SessionResponse;
import com.aijavamentor.dto.response.SessionResultResponse;
import com.aijavamentor.facade.LearningFacade;
import com.aijavamentor.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/sessions")
@Tag(name = OpenApiConfig.TAG_SESSIONS)
public class SessionController {

    private final LearningFacade learningFacade;

    // ======== PREPARE ========
    @Operation(summary = "Подготовить вопросы для сессии",
            description = "При нехватке пул доливается генерацией через AI - может занять время")
    @ApiResponse(responseCode = "200", description = "Сессия подготовлена")
    @ApiResponse(responseCode = "404", description = "Сессия не найдена")
    @ApiResponse(responseCode = "409", description = "В сессии нет вопросов, а её состояние не допускает подготовку")
    @ApiResponse(responseCode = "422", description = "Недостаточно вопросов по теме")
    @ApiResponse(responseCode = "503", description = "Бюджет на AI исчерпан или провайдер недоступен")
    @PostMapping("/{sessionId}/prepare")
    public CommonResponse<SessionResponse> prepareSession(
            @PathVariable String sessionId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return CommonResponse.success(learningFacade.prepareSession(sessionId, user.ownerId()));
    }

    // ======== START ========
    @Operation(summary = "Начать новую сессию обучения")
    @ApiResponse(responseCode = "201", description = "Сессия создана")
    @ApiResponse(responseCode = "400", description = "Длина сессии недоступна роли DEMO")
    @ApiResponse(responseCode = "429", description = "Демо-лимит сессий на режим исчерпан")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommonResponse<SessionResponse> startSession(
            @Valid @RequestBody StartSessionRequest request,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return CommonResponse.success(learningFacade.startSession(
                request.topicName(),
                request.mode(),
                request.sessionLength(),
                new RequesterContext(user.ownerId(), user.role()))
        );
    }

    // ======== GET ========
    @Operation(summary = "Получить состояние сессии",
            description = "Чистое чтение без сайд-эффектов: страница восстанавливает прогресс после перезагрузки")
    @ApiResponse(responseCode = "200", description = "Состояние сессии")
    @ApiResponse(responseCode = "404", description = "Сессия не найдена")
    @GetMapping("/{sessionId}")
    public CommonResponse<SessionResponse> getSession(
            @PathVariable String sessionId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return CommonResponse.success(learningFacade.getSession(sessionId, user.ownerId()));
    }

    // ======== NEXT QUESTION ========
    @Operation(summary = "Получить следующий вопрос в сессии")
    @ApiResponse(responseCode = "200", description = "Вопрос получен")
    @ApiResponse(responseCode = "404", description = "Сессия или вопрос не найдены")
    @ApiResponse(responseCode = "409", description = "Сессия не подготовлена, уже завершена или вопросы исчерпаны")
    @GetMapping("/{sessionId}/next-question")
    public CommonResponse<QuestionResponse> getNextQuestion(
            @PathVariable String sessionId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return CommonResponse.success(learningFacade.getNextQuestion(sessionId, user.ownerId()));
    }

    // ======== FINISH ========
    @Operation(summary = "Завершить сессию",
            description = "Считает итоговый балл и обновляет статистику по теме")
    @ApiResponse(responseCode = "200", description = "Сессия завершена")
    @ApiResponse(responseCode = "404", description = "Сессия не найдена")
    @ApiResponse(responseCode = "409", description = "Сессия не готова к завершению или прогресс изменился")
    @PostMapping("/{sessionId}/finish")
    public CommonResponse<SessionResultResponse> finishSession(
            @PathVariable String sessionId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return CommonResponse.success(learningFacade.finishSession(sessionId, user.ownerId()));
    }

}
