package com.aijavamentor.controller;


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
@Tag(name = "Answers", description = "Управление ответами пользователя")
public class AnswerController {

    private final LearningFacade learningFacade;

    // ======== SUBMIT ========
    @Operation(summary = "Отправить ответ на вопрос",
            description = "В QUIZ режиме — текст ответа. В FLASHCARD — selfEvaluation (KNOWN/UNKNOWN).")
    @ApiResponse(responseCode = "201", description = "Ответ сохранён")
    @ApiResponse(responseCode = "404", description = "Сессия не найдена")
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
    @Operation(summary = "Отправить ответ на вопрос с стриминговым AI фидбеком",
            description = "Только для QUIZ режима. Возвращает SSE поток с AI оценкой.")
    @ApiResponse(responseCode = "200", description = "SSE поток открыт")
    @ApiResponse(responseCode = "404", description = "Сессия не найдена")
    @PostMapping("/{sessionId}/answers/stream")
    public SseEmitter submitAnswerStream(
            @PathVariable String sessionId,
            @Valid @RequestBody SubmitAnswerRequest request,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return learningFacade.submitAnswerStream(sessionId, request, new RequesterContext(user.ownerId(), user.role()));
    }

}