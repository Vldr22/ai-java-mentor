package com.aijavamentor.controller;

import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.facade.AdminFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Административные операции над данными.
 * Используется для сброса и перегенерации вопросов по теме.
 */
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
}