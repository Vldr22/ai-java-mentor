package com.aijavamentor.security;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.constants.OwnerConstants;
import com.aijavamentor.constants.SecurityConstants;
import com.aijavamentor.domain.enums.UserRole;
import com.aijavamentor.properties.LoginRateLimitProperties;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@DisplayName("Security IT - цепочка фильтров: гость, роли, блэклист, rate-limit")
class SecurityChainIT extends BaseIntegrationTest {

    private static final String PUBLIC_PATH = "/api/v1/config";
    private static final String ADMIN_PATH = "/api/v1/admin/ai-usage/today";
    private static final String LOGIN_PATH = "/api/v1/auth/login";
    private static final String HEALTH_PATH = "/actuator/health";
    private static final String METRICS_PATH = "/actuator/metrics";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private TokenBlacklistService tokenBlacklistService;

    @Autowired
    private LoginRateLimitProperties loginRateLimitProperties;

    @Test
    @DisplayName("нет токена - визитёру выдаётся гостевая identity (cookie) и доступ к публичному")
    void noToken_shouldIssueGuestAndAllowPublic() throws Exception {
        mockMvc.perform(get(PUBLIC_PATH))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.SET_COOKIE));
    }

    @Test
    @DisplayName("ADMIN-токен - доступ к админскому эндпоинту")
    void adminToken_shouldAccessAdminEndpoint() throws Exception {
        mockMvc.perform(get(ADMIN_PATH).cookie(adminCookie()))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("гость (DEMO) - запрет на админский эндпоинт")
    void guest_shouldBeForbiddenOnAdminEndpoint() throws Exception {
        mockMvc.perform(get(ADMIN_PATH))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("ADMIN-токен который в blacklist - низводится до гостя, админский эндпоинт запрещён")
    void blacklistedToken_shouldBeDemotedToGuest() throws Exception {
        tokenBlacklistService.blacklist(OwnerConstants.ADMIN);

        mockMvc.perform(get(ADMIN_PATH).cookie(adminCookie()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DEMO - превышение лимита входа даёт 429")
    void demo_shouldBeRateLimited_onLogin() throws Exception {
        for (int i = 0; i < loginRateLimitProperties.capacity(); i++) {
            mockMvc.perform(post(LOGIN_PATH).contentType(MediaType.APPLICATION_JSON).content("{}"));
        }

        mockMvc.perform(post(LOGIN_PATH).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    @DisplayName("health открыт без токена - иначе проверка состояния контейнера не пройдёт")
    void health_shouldBePublic() throws Exception {
        mockMvc.perform(get(HEALTH_PATH))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("гость (DEMO) - запрет на служебные эндпоинты кроме health")
    void guest_shouldBeForbiddenOnActuatorEndpoint() throws Exception {
        mockMvc.perform(get(METRICS_PATH))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("ADMIN-токен - доступ к служебным эндпоинтам")
    void adminToken_shouldAccessActuatorEndpoint() throws Exception {
        mockMvc.perform(get(METRICS_PATH).cookie(adminCookie()))
                .andExpect(status().isOk());
    }

    private Cookie adminCookie() {
        String token = jwtTokenService.generateToken(OwnerConstants.ADMIN, UserRole.ADMIN);
        return new Cookie(SecurityConstants.COOKIE_NAME, token);
    }
}
