package com.aijavamentor.security;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.constants.SecurityConstants;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SelfEvaluation;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.domain.enums.UserRole;
import com.aijavamentor.dto.internal.TopicStatsUpdate;
import com.aijavamentor.dto.request.FlashcardAnswerRequest;
import com.aijavamentor.service.SessionService;
import com.aijavamentor.service.TopicStatsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@DisplayName("Data isolation IT - данные владельца недоступны другому владельцу")
class DataIsolationIT extends BaseIntegrationTest {

    private static final String OWNER_A = "owner-a";
    private static final String OWNER_B = "owner-b";
    private static final TopicName TOPIC = TopicName.OOP;
    private static final ContentType CONTENT = ContentType.THEORY;
    private static final String SESSIONS_PATH = "/api/v1/sessions";
    private static final String ADMIN_PATH = "/api/v1/admin/ai-usage/today";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private TopicStatsService topicStatsService;

    private String sessionId;

    @BeforeEach
    void setUp() {
        sessionId = sessionService.startSession(TOPIC, LearningMode.QUIZ, SessionLength.SHORT, OWNER_A).getId();
    }

    @Test
    @DisplayName("GET /sessions/{id} - владелец видит свою сессию, чужой получает 404")
    void getSession_shouldReturn404_forOtherOwner() throws Exception {
        mockMvc.perform(get(SESSIONS_PATH + "/{id}", sessionId).cookie(cookie(OWNER_A, UserRole.USER)))
                .andExpect(status().isOk());

        mockMvc.perform(get(SESSIONS_PATH + "/{id}", sessionId).cookie(cookie(OWNER_B, UserRole.USER)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /sessions/{id}/prepare - чужая сессия даёт 404")
    void prepare_shouldReturn404_forOtherOwner() throws Exception {
        mockMvc.perform(post(SESSIONS_PATH + "/{id}/prepare", sessionId).cookie(cookie(OWNER_B, UserRole.USER)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /sessions/{id}/next-question - чужая сессия даёт 404")
    void nextQuestion_shouldReturn404_forOtherOwner() throws Exception {
        mockMvc.perform(get(SESSIONS_PATH + "/{id}/next-question", sessionId).cookie(cookie(OWNER_B, UserRole.USER)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /sessions/{id}/answers - чужая сессия даёт 404")
    void submitAnswer_shouldReturn404_forOtherOwner() throws Exception {
        FlashcardAnswerRequest request = new FlashcardAnswerRequest("q-1", SelfEvaluation.KNOWN);

        mockMvc.perform(post(SESSIONS_PATH + "/{id}/answers", sessionId)
                        .cookie(cookie(OWNER_B, UserRole.USER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /sessions/{id}/answers/stream - чужая сессия даёт 404 до открытия потока")
    void submitAnswerStream_shouldReturn404_forOtherOwner() throws Exception {
        FlashcardAnswerRequest request = new FlashcardAnswerRequest("q-1", SelfEvaluation.KNOWN);

        mockMvc.perform(post(SESSIONS_PATH + "/{id}/answers/stream", sessionId)
                        .cookie(cookie(OWNER_B, UserRole.USER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /sessions/{id}/finish - чужая сессия даёт 404")
    void finish_shouldReturn404_forOtherOwner() throws Exception {
        mockMvc.perform(post(SESSIONS_PATH + "/{id}/finish", sessionId).cookie(cookie(OWNER_B, UserRole.USER)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /topics/{topic}/stats - статистика владельца недоступна другому")
    void topicStats_shouldReturn404_forOtherOwner() throws Exception {
        // given
        topicStatsService.updateStats(new TopicStatsUpdate(OWNER_A, TOPIC, CONTENT, 5, 8.0));

        // when & then
        mockMvc.perform(get("/api/v1/topics/{topic}/stats", TOPIC.name())
                        .param("contentType", CONTENT.name())
                        .cookie(cookie(OWNER_A, UserRole.USER)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/topics/{topic}/stats", TOPIC.name())
                        .param("contentType", CONTENT.name())
                        .cookie(cookie(OWNER_B, UserRole.USER)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("ADMIN-эндпоинт - аутентифицированный USER без прав админа получает 403")
    void adminEndpoint_shouldReturn403_forUserRole() throws Exception {
        mockMvc.perform(get(ADMIN_PATH).cookie(cookie(OWNER_B, UserRole.USER)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /auth/me - роль берётся из токена предъявителя")
    void currentUser_shouldReflectCookieOwnerRole() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me").cookie(cookie(OWNER_B, UserRole.USER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").value(UserRole.USER.name()));
    }

    private Cookie cookie(String ownerId, UserRole role) {
        return new Cookie(SecurityConstants.COOKIE_NAME, jwtTokenService.generateToken(ownerId, role));
    }
}