package com.aijavamentor.controller;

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
@Tag(name = "Sessions", description = "Управление сессиями обучения")
public class SessionController {

    private final LearningFacade learningFacade;

    // ======== PREPARE ========
    @Operation(summary = "Подготовить вопросы для сессии",
            description = "Выбирает уникальные вопросы для сессии. Может занять время при первом запуске темы.")
    @ApiResponse(responseCode = "200", description = "Сессия подготовлена")
    @ApiResponse(responseCode = "404", description = "Сессия не найдена")
    @ApiResponse(responseCode = "422", description = "Недостаточно вопросов по теме")
    @PostMapping("/{sessionId}/prepare")
    public CommonResponse<SessionResponse> prepareSession(
            @PathVariable String sessionId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return CommonResponse.success(learningFacade.prepareSession(sessionId, user.ownerId()));
    }

    // ======== START ========
    @Operation(summary = "Начать новую сессию обучения",
            description = "Создаёт сессию по выбранной теме и режиму обучения.")
    @ApiResponse(responseCode = "201", description = "Сессия успешно создана")
    @ApiResponse(responseCode = "400", description = "Некорректные данные запроса")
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

    // ======== NEXT QUESTION ========
    @Operation(summary = "Получить следующий вопрос в сессии")
    @ApiResponse(responseCode = "200", description = "Вопрос получен")
    @ApiResponse(responseCode = "404", description = "Сессия не найдена")
    @GetMapping("/{sessionId}/next-question")
    public CommonResponse<QuestionResponse> getNextQuestion(
            @PathVariable String sessionId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return CommonResponse.success(learningFacade.getNextQuestion(sessionId, user.ownerId()));
    }

    // ======== FINISH ========
    @Operation(summary = "Завершить сессию",
            description = "Завершает сессию и считает итоговый результат.")
    @ApiResponse(responseCode = "200", description = "Сессия завершена")
    @ApiResponse(responseCode = "404", description = "Сессия не найдена")
    @PostMapping("/{sessionId}/finish")
    public CommonResponse<SessionResultResponse> finishSession(
            @PathVariable String sessionId,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return CommonResponse.success(learningFacade.finishSession(sessionId, user.ownerId()));
    }

}
