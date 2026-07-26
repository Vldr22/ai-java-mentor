package com.aijavamentor.controller;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.constants.OwnerConstants;
import com.aijavamentor.constants.SecurityConstants;
import com.aijavamentor.domain.enums.UserRole;
import com.aijavamentor.security.JwtTokenService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Базовый класс web-тестов контроллеров: контекст с реальной security и {@link MockMvc}.
 * Даёт общие хелперы; фасады мокаются в наследниках.
 */
@AutoConfigureMockMvc
public abstract class BaseWebMvcTest extends BaseIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    private JwtTokenService jwtTokenService;

    /**
     * Cookie с валидным ADMIN-токеном для доступа к {@code /admin/**}.
     */
    protected Cookie adminCookie() {
        String token = jwtTokenService.generateToken(OwnerConstants.ADMIN, UserRole.ADMIN);
        return new Cookie(SecurityConstants.COOKIE_NAME, token);
    }
}
