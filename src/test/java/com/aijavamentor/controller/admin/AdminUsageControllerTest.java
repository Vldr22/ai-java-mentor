package com.aijavamentor.controller.admin;

import com.aijavamentor.controller.BaseWebMvcTest;
import com.aijavamentor.dto.response.AiUsageResponse;
import com.aijavamentor.exception.InvalidDateRangeException;
import com.aijavamentor.facade.admin.AdminUsageFacade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("AdminUsageController - веб-фрагмент (фасад замокан, доступ под ADMIN)")
class AdminUsageControllerTest extends BaseWebMvcTest {

    private static final String USAGE_PATH = "/api/v1/admin/ai-usage";
    private static final String START_DATE_PARAM = "startDate";
    private static final String END_DATE_PARAM = "endDate";
    private static final String START_DATE = "2026-07-01";
    private static final String END_DATE = "2026-07-10";

    @MockitoBean
    private AdminUsageFacade adminUsageFacade;

    @Test
    @DisplayName("GET /ai-usage - валидный диапазон дат возвращает 200 с расходом по дням")
    void getUsageRange_validRange_returnsOk() throws Exception {
        // given
        AiUsageResponse day = new AiUsageResponse(START_DATE, 100, 50, 10, 5, BigDecimal.ONE, 3);
        when(adminUsageFacade.getUsageRange(any(), any(), any())).thenReturn(List.of(day));

        // when & then
        mockMvc.perform(get(USAGE_PATH)
                        .cookie(adminCookie())
                        .param(START_DATE_PARAM, START_DATE)
                        .param(END_DATE_PARAM, END_DATE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].date").value(START_DATE));
    }

    @Test
    @DisplayName("GET /ai-usage - начальная дата позже конечной даёт 400")
    void getUsageRange_startAfterEnd_returnsBadRequest() throws Exception {
        // given
        when(adminUsageFacade.getUsageRange(any(), any(), any()))
                .thenThrow(InvalidDateRangeException.startAfterEnd(
                        LocalDate.parse(END_DATE), LocalDate.parse(START_DATE)));

        // when & then
        mockMvc.perform(get(USAGE_PATH)
                        .cookie(adminCookie())
                        .param(START_DATE_PARAM, END_DATE)
                        .param(END_DATE_PARAM, START_DATE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.BAD_REQUEST.value()));
    }

    @Test
    @DisplayName("GET /ai-usage - отсутствует обязательный endDate даёт 400")
    void getUsageRange_missingEndDate_returnsBadRequest() throws Exception {
        // when & then
        mockMvc.perform(get(USAGE_PATH)
                        .cookie(adminCookie())
                        .param(START_DATE_PARAM, START_DATE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.BAD_REQUEST.value()));
    }

    @Test
    @DisplayName("GET /ai-usage - невалидный формат даты даёт 400")
    void getUsageRange_invalidDateFormat_returnsBadRequest() throws Exception {
        // when & then
        mockMvc.perform(get(USAGE_PATH)
                        .cookie(adminCookie())
                        .param(START_DATE_PARAM, "not-a-date")
                        .param(END_DATE_PARAM, END_DATE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.BAD_REQUEST.value()));
    }
}
