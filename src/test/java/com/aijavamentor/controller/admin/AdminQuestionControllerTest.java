package com.aijavamentor.controller.admin;

import com.aijavamentor.controller.BaseWebMvcTest;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.PagedResponse;
import com.aijavamentor.dto.response.QuestionPoolResponse;
import com.aijavamentor.dto.response.QuestionPoolStatusResponse;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.facade.admin.AdminQuestionFacade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("AdminQuestionController - веб-фрагмент (фасад замокан, доступ под ADMIN)")
class AdminQuestionControllerTest extends BaseWebMvcTest {

    private static final String QUESTION_BY_ID = "/api/v1/admin/questions/{id}";
    private static final String POOL_QUESTIONS = "/api/v1/admin/topics/{topicName}/questions";
    private static final String POOL_STATUS = "/api/v1/admin/questions/pool-status";
    private static final String CONTENT_TYPE_PARAM = "contentType";

    @MockitoBean
    private AdminQuestionFacade adminQuestionFacade;

    @Test
    @DisplayName("GET /questions/{id} - несуществующий вопрос даёт 404")
    void getQuestion_missing_returnsNotFound() throws Exception {
        // given
        String id = "missing";
        when(adminQuestionFacade.getQuestion(any()))
                .thenThrow(ResourceNotFoundException.questionById(id));

        // when & then
        mockMvc.perform(get(QUESTION_BY_ID, id).cookie(adminCookie()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.NOT_FOUND.value()));
    }

    @Test
    @DisplayName("DELETE /questions/{id} - существующий вопрос удаляется с 204")
    void deleteQuestion_existing_returnsNoContent() throws Exception {
        // when & then
        mockMvc.perform(delete(QUESTION_BY_ID, "q-1").cookie(adminCookie()))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /questions/{id} - несуществующий вопрос даёт 404")
    void deleteQuestion_missing_returnsNotFound() throws Exception {
        // given
        String id = "missing";
        doThrow(ResourceNotFoundException.questionById(id))
                .when(adminQuestionFacade).deleteQuestion(eq(id));

        // when & then
        mockMvc.perform(delete(QUESTION_BY_ID, id).cookie(adminCookie()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.NOT_FOUND.value()));
    }

    @Test
    @DisplayName("GET /topics/{topic}/questions - отсутствует обязательный contentType даёт 400")
    void getPoolQuestions_missingContentType_returnsBadRequest() throws Exception {
        // when & then
        mockMvc.perform(get(POOL_QUESTIONS, TopicName.OOP.name()).cookie(adminCookie()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.BAD_REQUEST.value()));
    }

    @Test
    @DisplayName("GET /topics/{topic}/questions - постраничный список пула возвращает 200")
    void getPoolQuestions_returnsOk() throws Exception {
        // given
        QuestionPoolResponse question = new QuestionPoolResponse(
                "q-1", TopicName.OOP, ContentType.THEORY, "Что такое JVM?", 5, 9, null);
        when(adminQuestionFacade.getPoolQuestions(any()))
                .thenReturn(new PagedResponse<>(List.of(question), 0, 20, 1, 1));

        // when & then
        mockMvc.perform(get(POOL_QUESTIONS, TopicName.OOP.name())
                        .cookie(adminCookie())
                        .param(CONTENT_TYPE_PARAM, ContentType.THEORY.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].id").value("q-1"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    @DisplayName("DELETE /topics/{topic}/questions - удаление пула темы возвращает 204")
    void deleteTopicQuestions_returnsNoContent() throws Exception {
        // when & then
        mockMvc.perform(delete(POOL_QUESTIONS, TopicName.OOP.name())
                        .cookie(adminCookie())
                        .param(CONTENT_TYPE_PARAM, ContentType.THEORY.name()))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /questions/{id} - существующий вопрос возвращает 200 с телом")
    void getQuestion_existing_returnsOk() throws Exception {
        // given
        QuestionPoolResponse question = new QuestionPoolResponse(
                "q-1", TopicName.OOP, ContentType.THEORY, "Что такое JVM?", 5, 9, null);
        when(adminQuestionFacade.getQuestion(any())).thenReturn(question);

        // when & then
        mockMvc.perform(get(QUESTION_BY_ID, "q-1").cookie(adminCookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("q-1"))
                .andExpect(jsonPath("$.data.content").value("Что такое JVM?"))
                .andExpect(jsonPath("$.data.topicName").value(TopicName.OOP.name()))
                .andExpect(jsonPath("$.data.contentType").value(ContentType.THEORY.name()));
    }

    @Test
    @DisplayName("GET /questions/pool-status - обзор наполнения пула возвращает 200")
    void getPoolStatus_returnsOk() throws Exception {
        // given
        QuestionPoolStatusResponse status = new QuestionPoolStatusResponse(TopicName.OOP, ContentType.THEORY, 8, 20);
        when(adminQuestionFacade.getPoolStatus()).thenReturn(List.of(status));

        // when & then
        mockMvc.perform(get(POOL_STATUS).cookie(adminCookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].topicName").value(TopicName.OOP.name()))
                .andExpect(jsonPath("$.data[0].count").value(8));
    }
}
