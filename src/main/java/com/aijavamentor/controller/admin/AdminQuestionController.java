package com.aijavamentor.controller.admin;

import com.aijavamentor.config.OpenApiConfig;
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
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME)
@Tag(name = OpenApiConfig.TAG_ADMIN_QUESTIONS)
public class AdminQuestionController {

    private final AdminQuestionFacade adminQuestionFacade;

    @Operation(summary = "Просмотр пула вопросов темы",
            description = "Постраничный список с поиском по содержимому и сортировкой")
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

    @Operation(summary = "Удалить вопросы темы по типу контента",
            description = "Пул будет перегенерирован при следующей сессии")
    @ApiResponse(responseCode = "204", description = "Вопросы удалены")
    @DeleteMapping("/topics/{topicName}/questions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTopicQuestions(
            @PathVariable TopicName topicName,
            @RequestParam ContentType contentType) {
        adminQuestionFacade.deleteTopicQuestions(topicName, contentType);
    }

    @Operation(summary = "Обзор пула вопросов по темам",
            description = "По каждой паре тема и тип контента: накоплено против лимита")
    @ApiResponse(responseCode = "200", description = "Обзор получен")
    @GetMapping("/questions/pool-status")
    public CommonResponse<List<QuestionPoolStatusResponse>> getPoolStatus() {
        return CommonResponse.success(adminQuestionFacade.getPoolStatus());
    }

    @Operation(summary = "Вопрос по id")
    @ApiResponse(responseCode = "200", description = "Вопрос получен")
    @ApiResponse(responseCode = "404", description = "Вопрос не найден")
    @GetMapping("/questions/{id}")
    public CommonResponse<QuestionPoolResponse> getQuestion(@PathVariable String id) {
        return CommonResponse.success(adminQuestionFacade.getQuestion(id));
    }

    @Operation(summary = "Удалить вопрос по id",
            description = "Удаляет из MongoDB, кэша и рейтинга")
    @ApiResponse(responseCode = "204", description = "Вопрос удалён")
    @ApiResponse(responseCode = "404", description = "Вопрос не найден")
    @DeleteMapping("/questions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuestion(@PathVariable String id) {
        adminQuestionFacade.deleteQuestion(id);
    }
}