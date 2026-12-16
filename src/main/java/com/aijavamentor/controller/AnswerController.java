package com.aijavamentor.controller;


import com.aijavamentor.config.OpenApiConfig;
import com.aijavamentor.dto.CommonResponse;
import com.aijavamentor.dto.internal.RequesterContext;
import com.aijavamentor.dto.request.SubmitAnswerRequest;
import com.aijavamentor.dto.response.AnswerResponse;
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
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/sessions")
@Tag(name = OpenApiConfig.TAG_ANSWERS)
public class AnswerController {

    private final LearningFacade learningFacade;

    // ======== SUBMIT ========
    @Operation(summary = "Отправить ответ на вопрос",
            description = "Только для FLASHCARD: самооценка KNOWN/UNKNOWN")
    @ApiResponse(responseCode = "201", description = "Ответ сохранён")
    @ApiResponse(responseCode = "400", description = "Режим не совпадает с сессией или не поддерживает обычный ответ")
    @ApiResponse(responseCode = "404", description = "Сессия или вопрос не найдены")
    @ApiResponse(responseCode = "409", description = "Сессия неактивна, ответ уже обрабатывается или вопрос не текущий")
    @PostMapping("/{sessionId}/answers")
    @ResponseStatus(HttpStatus.CREATED)
    public CommonResponse<AnswerResponse> submitAnswer(
            @PathVariable String sessionId,
            @Valid @RequestBody SubmitAnswerRequest request,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return CommonResponse.success(learningFacade.submitAnswer(sessionId, request, user.ownerId()));
    }

    // ======== SUBMIT STREAM ========
    @Operation(summary = "Отправить ответ со стриминговым AI-фидбеком",
            description = "Для QUIZ и CODE_REVIEW: SSE-поток с оценкой")
    @ApiResponse(responseCode = "200", description = "SSE-поток открыт")
    @ApiResponse(responseCode = "400", description = "Режим не совпадает с сессией или не поддерживает стриминг")
    @ApiResponse(responseCode = "404", description = "Сессия или вопрос не найдены")
    @ApiResponse(responseCode = "409", description = "SSE-поток не открыт. Сессия неактивна, ответ уже обрабатывается или вопрос не текущий")
    @ApiResponse(responseCode = "429", description = "Демо-лимит вопросов исчерпан")
    @ApiResponse(responseCode = "503", description = "Бюджет на AI исчерпан или провайдер недоступен")
    @PostMapping("/{sessionId}/answers/stream")
    public SseEmitter submitAnswerStream(
            @PathVariable String sessionId,
            @Valid @RequestBody SubmitAnswerRequest request,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return learningFacade.submitAnswerStream(sessionId, request, new RequesterContext(user.ownerId(), user.role()));
    }

}
