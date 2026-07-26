package com.aijavamentor.controller.admin;

import com.aijavamentor.controller.BaseWebMvcTest;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.dto.response.TopicStatsResponse;
import com.aijavamentor.facade.TopicStatsFacade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("AdminOwnerController - веб-фрагмент (фасад замокан, доступ под ADMIN)")
class AdminOwnerControllerTest extends BaseWebMvcTest {

    private static final String OWNER_STATS_PATH = "/api/v1/admin/owners/{ownerId}/stats";
    private static final String CONTENT_TYPE_PARAM = "contentType";
    private static final String OWNER_ID = "owner-1";

    @MockitoBean
    private TopicStatsFacade topicStatsFacade;

    @Test
    @DisplayName("GET /owners/{id}/stats - статистика владельца возвращает 200")
    void getOwnerStats_returnsOk() throws Exception {
        // given
        TopicStatsResponse stats = new TopicStatsResponse("OOP", ContentType.THEORY, 2, 20, 8.0, null);
        when(topicStatsFacade.getAllStats(any(), any())).thenReturn(List.of(stats));

        // when & then
        mockMvc.perform(get(OWNER_STATS_PATH, OWNER_ID)
                        .cookie(adminCookie())
                        .param(CONTENT_TYPE_PARAM, ContentType.THEORY.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].contentType").value(ContentType.THEORY.name()));
    }

    @Test
    @DisplayName("DELETE /owners/{id}/stats - очистка статистики возвращает 204")
    void deleteOwnerStats_returnsNoContent() throws Exception {
        // when & then
        mockMvc.perform(delete(OWNER_STATS_PATH, OWNER_ID)
                        .cookie(adminCookie())
                        .param(CONTENT_TYPE_PARAM, ContentType.THEORY.name()))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /owners/{id}/stats - отсутствует обязательный contentType даёт 400")
    void deleteOwnerStats_missingContentType_returnsBadRequest() throws Exception {
        // when & then
        mockMvc.perform(delete(OWNER_STATS_PATH, OWNER_ID)
                        .cookie(adminCookie()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.BAD_REQUEST.value()));
    }
}
