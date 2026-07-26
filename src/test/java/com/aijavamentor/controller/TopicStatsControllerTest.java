package com.aijavamentor.controller;

import com.aijavamentor.domain.enums.ApiResponseStatus;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.response.TopicStatsResponse;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.facade.TopicStatsFacade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("TopicStatsController - веб-фрагмент (фасад замокан, security реальная)")
class TopicStatsControllerTest extends BaseWebMvcTest {

    private static final String TOPICS_PATH = "/api/v1/topics";
    private static final String STATS_BY_TOPIC = TOPICS_PATH + "/{topicName}/stats";
    private static final String CONTENT_TYPE_PARAM = "contentType";

    @MockitoBean
    private TopicStatsFacade topicStatsFacade;

    @Test
    @DisplayName("GET /topics/{topic}/stats - существующая статистика возвращает 200 с телом")
    void getStats_existing_returnsOk() throws Exception {
        // given
        TopicStatsResponse response = new TopicStatsResponse(
                TopicName.OOP.name(), ContentType.THEORY, 3, 30, 7.5, null);
        when(topicStatsFacade.getStats(any(), any(), any())).thenReturn(response);

        // when & then
        mockMvc.perform(get(STATS_BY_TOPIC, TopicName.OOP.name())
                        .param(CONTENT_TYPE_PARAM, ContentType.THEORY.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(ApiResponseStatus.SUCCESS.name()))
                .andExpect(jsonPath("$.data.topicName").value(TopicName.OOP.name()))
                .andExpect(jsonPath("$.data.contentType").value(ContentType.THEORY.name()));
    }

    @Test
    @DisplayName("GET /topics/{topic}/stats - нет данных по теме даёт 404")
    void getStats_missing_returnsNotFound() throws Exception {
        // given
        when(topicStatsFacade.getStats(any(), any(), any()))
                .thenThrow(ResourceNotFoundException.topicStatsByName(TopicName.OOP.name()));

        // when & then
        mockMvc.perform(get(STATS_BY_TOPIC, TopicName.OOP.name())
                        .param(CONTENT_TYPE_PARAM, ContentType.THEORY.name()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.NOT_FOUND.value()));
    }

    @Test
    @DisplayName("GET /topics/{topic}/stats - отсутствует обязательный contentType даёт 400")
    void getStats_missingContentType_returnsBadRequest() throws Exception {
        // when & then
        mockMvc.perform(get(STATS_BY_TOPIC, TopicName.OOP.name()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.BAD_REQUEST.value()));
    }

    @Test
    @DisplayName("GET /topics/{topic}/stats - невалидное значение contentType даёт 400")
    void getStats_invalidContentType_returnsBadRequest() throws Exception {
        // when & then
        mockMvc.perform(get(STATS_BY_TOPIC, TopicName.OOP.name())
                        .param(CONTENT_TYPE_PARAM, "BOGUS"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.BAD_REQUEST.value()));
    }
}
