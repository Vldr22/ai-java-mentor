package com.aijavamentor.controller;

import com.aijavamentor.constants.SecurityConstants;
import com.aijavamentor.domain.enums.ApiResponseStatus;
import com.aijavamentor.domain.enums.UserRole;
import com.aijavamentor.dto.internal.AuthResult;
import com.aijavamentor.dto.request.LoginRequest;
import com.aijavamentor.dto.response.LoginResponse;
import com.aijavamentor.exception.InvalidCredentialsException;
import com.aijavamentor.facade.AuthFacade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("AuthController - веб-фрагмент (фасад замокан, security реальная)")
class AuthControllerTest extends BaseWebMvcTest {

    private static final String LOGIN_PATH = "/api/v1/auth/login";
    private static final String LOGOUT_PATH = "/api/v1/auth/logout";

    @MockitoBean
    private AuthFacade authFacade;

    @Test
    @DisplayName("POST /auth/login - валидный ключ возвращает 200, роль и ставит cookie с токеном")
    void login_validKey_returnsOkWithCookie() throws Exception {
        // given
        LoginRequest request = new LoginRequest("ajm_valid-key");
        ResponseCookie cookie = ResponseCookie.from(SecurityConstants.COOKIE_NAME, "token-1").build();
        when(authFacade.login(any())).thenReturn(new AuthResult(cookie, new LoginResponse(UserRole.ADMIN)));

        // when & then
        mockMvc.perform(post(LOGIN_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.SET_COOKIE))
                .andExpect(jsonPath("$.status").value(ApiResponseStatus.SUCCESS.name()))
                .andExpect(jsonPath("$.data.role").value(UserRole.ADMIN.name()));
    }

    @Test
    @DisplayName("POST /auth/login - неверный ключ даёт 401")
    void login_invalidKey_returnsUnauthorized() throws Exception {
        // given
        LoginRequest request = new LoginRequest("ajm_wrong-key");
        when(authFacade.login(any())).thenThrow(InvalidCredentialsException.invalidKey());

        // when & then
        mockMvc.perform(post(LOGIN_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.UNAUTHORIZED.value()));
    }

    @Test
    @DisplayName("POST /auth/login - пустой ключ даёт 400")
    void login_blankKey_returnsBadRequest() throws Exception {
        // given
        LoginRequest request = new LoginRequest("");

        // when & then
        mockMvc.perform(post(LOGIN_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.BAD_REQUEST.value()));
    }

    @Test
    @DisplayName("POST /auth/logout - возвращает 204 и очищает cookie")
    void logout_returnsNoContentWithClearedCookie() throws Exception {
        // given
        ResponseCookie cleared = ResponseCookie.from(SecurityConstants.COOKIE_NAME, "").maxAge(0).build();
        when(authFacade.logout()).thenReturn(cleared);

        // when & then
        mockMvc.perform(post(LOGOUT_PATH))
                .andExpect(status().isNoContent())
                .andExpect(header().exists(HttpHeaders.SET_COOKIE));
    }
}
