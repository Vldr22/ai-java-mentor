package com.aijavamentor.controller;

import com.aijavamentor.constants.OwnerConstants;
import com.aijavamentor.domain.enums.ApiResponseStatus;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.SessionStatus;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.domain.enums.UserRole;
import com.aijavamentor.dto.internal.RequesterContext;
import com.aijavamentor.dto.request.StartSessionRequest;
import com.aijavamentor.dto.response.SessionResponse;
import com.aijavamentor.exception.BudgetExceededException;
import com.aijavamentor.exception.InsufficientQuestionsException;
import com.aijavamentor.exception.InvalidSessionStateException;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.facade.LearningFacade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("SessionController - веб-фрагмент (фасад замокан, security реальная)")
class SessionControllerTest extends BaseWebMvcTest {

    private static final String SESSIONS_PATH = "/api/v1/sessions";

    @MockitoBean
    private LearningFacade learningFacade;

    @Test
    @DisplayName("POST /sessions - валидный запрос создаёт сессию и возвращает 201")
    void startSession_validRequest_returnsCreated() throws Exception {
        // given
        String sessionId = "session-1";
        StartSessionRequest request = new StartSessionRequest(
                TopicName.OOP, LearningMode.QUIZ, SessionLength.MEDIUM);
        SessionResponse response = new SessionResponse(
                sessionId, TopicName.OOP.name(), LearningMode.QUIZ, SessionLength.MEDIUM,
                SessionStatus.CREATED, 0, null);

        when(learningFacade.startSession(any(), any(), any(), any())).thenReturn(response);

        // when & then
        mockMvc.perform(post(SESSIONS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(ApiResponseStatus.SUCCESS.name()))
                .andExpect(jsonPath("$.data.sessionId").value(sessionId))
                .andExpect(jsonPath("$.data.mode").value(LearningMode.QUIZ.name()));
    }

    @Test
    @DisplayName("POST /sessions - параметры тела и владелец из токена пробрасываются в фасад без искажений")
    void startSession_forwardsRequestAndRequesterToFacade() throws Exception {
        // given
        StartSessionRequest request = new StartSessionRequest(TopicName.OOP, LearningMode.QUIZ, SessionLength.MEDIUM);
        when(learningFacade.startSession(any(), any(), any(), any())).thenReturn(
                new SessionResponse("s-1", TopicName.OOP.name(), LearningMode.QUIZ, SessionLength.MEDIUM,
                        SessionStatus.CREATED, 0, null));

        // when
        mockMvc.perform(post(SESSIONS_PATH)
                        .cookie(adminCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        // then
        ArgumentCaptor<TopicName> topicCaptor = ArgumentCaptor.forClass(TopicName.class);
        ArgumentCaptor<LearningMode> modeCaptor = ArgumentCaptor.forClass(LearningMode.class);
        ArgumentCaptor<SessionLength> lengthCaptor = ArgumentCaptor.forClass(SessionLength.class);
        ArgumentCaptor<RequesterContext> requesterCaptor = ArgumentCaptor.forClass(RequesterContext.class);
        verify(learningFacade).startSession(
                topicCaptor.capture(), modeCaptor.capture(), lengthCaptor.capture(), requesterCaptor.capture());

        assertThat(topicCaptor.getValue()).isEqualTo(TopicName.OOP);
        assertThat(modeCaptor.getValue()).isEqualTo(LearningMode.QUIZ);
        assertThat(lengthCaptor.getValue()).isEqualTo(SessionLength.MEDIUM);
        assertThat(requesterCaptor.getValue().ownerId()).isEqualTo(OwnerConstants.ADMIN);
        assertThat(requesterCaptor.getValue().role()).isEqualTo(UserRole.ADMIN);
    }

    @Test
    @DisplayName("POST /sessions - невалидное тело (нет режима) даёт 400")
    void startSession_missingMode_returnsBadRequest() throws Exception {
        // given
        StartSessionRequest request = new StartSessionRequest(TopicName.OOP, null, SessionLength.MEDIUM);

        // when & then
        mockMvc.perform(post(SESSIONS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(ApiResponseStatus.ERROR.name()))
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.BAD_REQUEST.value()));
    }

    @Test
    @DisplayName("POST /sessions/{id}/prepare - нехватка вопросов по теме даёт 422")
    void prepareSession_insufficientQuestions_returnsUnprocessable() throws Exception {
        // given
        String sessionId = "session-1";
        when(learningFacade.prepareSession(any(), any()))
                .thenThrow(InsufficientQuestionsException.forTopic(TopicName.OOP.name(), 10, 3));

        // when & then
        mockMvc.perform(post(SESSIONS_PATH + "/{sessionId}/prepare", sessionId))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.UNPROCESSABLE_ENTITY.value()));
    }

    @Test
    @DisplayName("POST /sessions/{id}/prepare - исчерпанный бюджет на AI даёт 503")
    void prepareSession_budgetExceeded_returnsServiceUnavailable() throws Exception {
        // given
        String sessionId = "session-1";
        when(learningFacade.prepareSession(any(), any()))
                .thenThrow(BudgetExceededException.dailyLimitReached());

        // when & then
        mockMvc.perform(post(SESSIONS_PATH + "/{sessionId}/prepare", sessionId))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.SERVICE_UNAVAILABLE.value()));
    }

    @Test
    @DisplayName("GET /sessions/{id} - возвращает состояние сессии со статусом жизненного цикла")
    void getSession_existingSession_returnsStateWithStatus() throws Exception {
        // given
        String sessionId = "session-1";
        when(learningFacade.getSession(any(), any())).thenReturn(new SessionResponse(
                sessionId, TopicName.OOP.name(), LearningMode.QUIZ, SessionLength.MEDIUM,
                SessionStatus.ACTIVE, 2, null));

        // when & then
        mockMvc.perform(get(SESSIONS_PATH + "/{sessionId}", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(ApiResponseStatus.SUCCESS.name()))
                .andExpect(jsonPath("$.data.sessionId").value(sessionId))
                .andExpect(jsonPath("$.data.status").value(SessionStatus.ACTIVE.name()))
                .andExpect(jsonPath("$.data.totalQuestions").value(2));
    }

    @Test
    @DisplayName("GET /sessions/{id} - несуществующая сессия даёт 404")
    void getSession_sessionNotFound_returnsNotFound() throws Exception {
        // given
        String sessionId = "missing";
        when(learningFacade.getSession(any(), any()))
                .thenThrow(ResourceNotFoundException.sessionById(sessionId));

        // when & then
        mockMvc.perform(get(SESSIONS_PATH + "/{sessionId}", sessionId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.NOT_FOUND.value()));
    }

    @Test
    @DisplayName("GET /sessions/{id}/next-question - несуществующая сессия даёт 404")
    void getNextQuestion_sessionNotFound_returnsNotFound() throws Exception {
        // given
        String sessionId = "missing";
        when(learningFacade.getNextQuestion(any(), any()))
                .thenThrow(ResourceNotFoundException.sessionById(sessionId));

        // when & then
        mockMvc.perform(get(SESSIONS_PATH + "/{sessionId}/next-question", sessionId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.NOT_FOUND.value()));
    }

    @Test
    @DisplayName("GET /sessions/{id}/next-question - вопросы исчерпаны даёт 409")
    void getNextQuestion_questionsExhausted_returnsConflict() throws Exception {
        // given
        String sessionId = "session-1";
        when(learningFacade.getNextQuestion(any(), any()))
                .thenThrow(InvalidSessionStateException.questionsExhausted(sessionId));

        // when & then
        mockMvc.perform(get(SESSIONS_PATH + "/{sessionId}/next-question", sessionId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.CONFLICT.value()));
    }
}
