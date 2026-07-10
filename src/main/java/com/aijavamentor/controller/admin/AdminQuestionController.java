package com.aijavamentor.controller.admin;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.QuestionSortBy;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.CommonResponse;
import com.aijavamentor.dto.PagedResponse;
import com.aijavamentor.dto.internal.QuestionPoolQuery;
import com.aijavamentor.dto.response.QuestionPoolResponse;
import com.aijavamentor.dto.response.QuestionPoolStatusResponse;
import com.aijavamentor.facade.admin.AdminQuestionFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin")
@Tag(name = "Admin: пул вопросов", description = "Просмотр, поиск и удаление вопросов пула")
public class AdminQuestionController {

    private final AdminQuestionFacade adminQuestionFacade;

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
        return CommonResponse.success(adminQuestionFacade.getPoolQuestions(
                new QuestionPoolQuery(topicName, contentType, search, sortBy, direction, page, size)));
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
        adminQuestionFacade.deleteTopicQuestions(topicName, contentType);
    }

    @Operation(summary = "Обзор пула вопросов по темам",
            description = "По каждой паре тема + тип контента: сколько вопросов накоплено против лимита.")
    @ApiResponse(responseCode = "200", description = "Обзор получен")
    @GetMapping("/questions/pool-status")
    public CommonResponse<List<QuestionPoolStatusResponse>> getPoolStatus() {
        return CommonResponse.success(adminQuestionFacade.getPoolStatus());
    }

    @Operation(summary = "Вопрос по id",
            description = "Полные данные вопроса: содержимое, частота использования, лучший балл и ответ.")
    @ApiResponse(responseCode = "200", description = "Вопрос получен")
    @ApiResponse(responseCode = "404", description = "Вопрос не найден")
    @GetMapping("/questions/{id}")
    public CommonResponse<QuestionPoolResponse> getQuestion(@PathVariable String id) {
        return CommonResponse.success(adminQuestionFacade.getQuestion(id));
    }

    @Operation(summary = "Удалить вопрос",
            description = "Удаляет вопрос из MongoDB, кэша и рейтинга по id.")
    @ApiResponse(responseCode = "204", description = "Вопрос удалён")
    @ApiResponse(responseCode = "404", description = "Вопрос не найден")
    @DeleteMapping("/questions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuestion(@PathVariable String id) {
        adminQuestionFacade.deleteQuestion(id);
    }
}