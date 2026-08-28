package com.aijavamentor.security;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.constants.OwnerConstants;
import com.aijavamentor.constants.SecurityConstants;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.UserRole;
import com.aijavamentor.properties.LoginRateLimitProperties;
import com.aijavamentor.properties.RateLimitProperties;
import com.aijavamentor.properties.SecurityProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@DisplayName("Security IT - цепочка фильтров: гость, роли, блэклист, rate-limit")
class SecurityChainIT extends BaseIntegrationTest {

    private static final String PUBLIC_PATH = "/api/v1/config";
    private static final String CURRENT_USER_PATH = "/api/v1/auth/me";
    private static final String METERED_PATH = "/api/v1/topics/stats";
    private static final String ADMIN_PATH = "/api/v1/admin/ai-usage/today";
    private static final String LOGIN_PATH = "/api/v1/auth/login";
    private static final String LOGOUT_PATH = "/api/v1/auth/logout";
    private static final String HEALTH_PATH = "/actuator/health";
    private static final String METRICS_PATH = "/actuator/metrics";
    private static final String CONTENT_TYPE_PARAM = "contentType";

    /** Отдельный адрес: бакет считается по IP, и исчерпанный не должен влиять на остальные тесты. */
    private static final String CLIENT_IP = "203.0.113.10";

    /** Столько остаётся жить токену, которому пора продлеваться. */
    private static final Duration ALMOST_EXPIRED = Duration.ofMinutes(1);

    private static final String CLEARED_COOKIE_MARKER = "Max-Age=0";

    private static final int ONE_MINUTE_SECONDS = 60;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private TokenRevocationService tokenRevocationService;

    @Autowired
    private LoginRateLimitProperties loginRateLimitProperties;

    @Autowired
    private RateLimitProperties rateLimitProperties;

    @Autowired
    private RateLimitService rateLimitService;

    @Autowired
    private SecurityProperties securityProperties;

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
    @DisplayName("отозванный ADMIN-токен - низводится до гостя, админский эндпоинт запрещён")
    void revokedToken_shouldBeDemotedToGuest() throws Exception {
        // given - токен выпущен раньше отзыва
        Cookie cookie = adminCookieIssuedEarlier();

        // when
        tokenRevocationService.revoke(OwnerConstants.ADMIN);

        // then
        mockMvc.perform(get(ADMIN_PATH).cookie(cookie))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("после отзыва новый токен работает - повторный вход не заблокирован")
    void tokenIssuedAfterRevoke_shouldBeAccepted() throws Exception {
        // given
        tokenRevocationService.revoke(OwnerConstants.ADMIN);

        // when & then
        mockMvc.perform(get(ADMIN_PATH).cookie(adminCookie()))
                .andExpect(status().isOk());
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
    @DisplayName("DEMO - исчерпанный общий лимит даёт 429 на обычном запросе")
    void demo_shouldBeRateLimited_whenAllRequestsUsed() throws Exception {
        useAllRequests();

        mockMvc.perform(get(METERED_PATH)
                        .with(fromClientIp())
                        .param(CONTENT_TYPE_PARAM, ContentType.THEORY.name()))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    @DisplayName("DEMO - конфигурация и роль доступны при исчерпанном лимите")
    void demo_configAndRole_shouldStayAvailable_whenAllRequestsUsed() throws Exception {
        useAllRequests();

        mockMvc.perform(get(PUBLIC_PATH).with(fromClientIp()))
                .andExpect(status().isOk());

        mockMvc.perform(get(CURRENT_USER_PATH).with(fromClientIp()))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("токен на исходе - продлевается, в ответе новая cookie")
    void expiringToken_shouldBeRenewed() throws Exception {
        mockMvc.perform(get(PUBLIC_PATH).cookie(expiringCookie()))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.SET_COOKIE));
    }

    @Test
    @DisplayName("свежий токен - не продлевается, cookie не переставляется")
    void freshToken_shouldNotBeRenewed() throws Exception {
        mockMvc.perform(get(PUBLIC_PATH).cookie(adminCookie()))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));
    }

    @Test
    @DisplayName("выход - прежний токен перестаёт работать")
    void logout_shouldRevokeToken() throws Exception {
        // given - токен выпущен раньше выхода
        Cookie cookie = adminCookieIssuedEarlier();

        // when
        mockMvc.perform(post(LOGOUT_PATH).cookie(cookie))
                .andExpect(status().isNoContent());

        // then
        mockMvc.perform(get(ADMIN_PATH).cookie(cookie))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("выход - токен на исходе не продлевается, cookie только гасится")
    void logout_shouldNotRenewExpiringToken() throws Exception {
        // when
        MvcResult result = mockMvc.perform(post(LOGOUT_PATH).cookie(expiringCookie()))
                .andExpect(status().isNoContent())
                .andReturn();

        // then
        List<String> setCookies = result.getResponse().getHeaders(HttpHeaders.SET_COOKIE);

        assertThat(setCookies).hasSize(1);
        assertThat(setCookies.getFirst()).contains(CLEARED_COOKIE_MARKER);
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

    /**
     * Тратит весь запас запросов гостя напрямую: гонять ради этого шесть десятков запросов
     * через контроллеры долго, а к проверяемому подготовка отношения не имеет.
     */
    private void useAllRequests() {
        for (int i = 0; i < rateLimitProperties.capacity(); i++) {
            rateLimitService.tryConsume(CLIENT_IP);
        }
    }

    /**
     * Запрос с того же адреса, чей бакет опустошён - иначе счёт пойдёт по другому ключу.
     */
    private static RequestPostProcessor fromClientIp() {
        return request -> {
            request.setRemoteAddr(CLIENT_IP);
            return request;
        };
    }

    private Cookie adminCookie() {
        String token = jwtTokenService.generateToken(OwnerConstants.ADMIN, UserRole.ADMIN);
        return new Cookie(SecurityConstants.COOKIE_NAME, token);
    }

    /**
     * Токен, выпущенный минуту назад. Отметка отзыва хранится с точностью до секунды, поэтому
     * токен и отзыв должны попадать в разные секунды - иначе токен переживёт свой отзыв.
     */
    private Cookie adminCookieIssuedEarlier() {
        Instant issuedAt = Instant.now().minusSeconds(ONE_MINUTE_SECONDS);
        String token = Jwts.builder()
                .subject(OwnerConstants.ADMIN)
                .claim(SecurityConstants.ROLE_CLAIM, UserRole.ADMIN.name())
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(issuedAt.plus(securityProperties.jwt().ttl())))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(securityProperties.jwt().secret())))
                .compact();

        return new Cookie(SecurityConstants.COOKIE_NAME, token);
    }

    /**
     * Токен, которому осталось жить минуту: подписан тем же секретом, но выпущен на короткий срок.
     * Так положительный случай продления проверяется без подмены часов и без пауз.
     */
    private Cookie expiringCookie() {
        SecurityProperties shortLived = new SecurityProperties(
                securityProperties.adminKey(),
                new SecurityProperties.Jwt(securityProperties.jwt().secret(), ALMOST_EXPIRED),
                false);
        String token = new JwtTokenService(shortLived).generateToken(OwnerConstants.ADMIN, UserRole.ADMIN);

        return new Cookie(SecurityConstants.COOKIE_NAME, token);
    }
}
