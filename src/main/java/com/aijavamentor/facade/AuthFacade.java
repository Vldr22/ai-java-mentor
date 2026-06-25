package com.aijavamentor.facade;

import com.aijavamentor.dto.internal.AuthResult;
import com.aijavamentor.dto.internal.LoginResult;
import com.aijavamentor.dto.response.LoginResponse;
import com.aijavamentor.security.CookieService;
import com.aijavamentor.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * Координация входа: токен из AuthService -> cookie через CookieService.
 */
@Component
@RequiredArgsConstructor
public class AuthFacade {

    private final AuthService authService;
    private final CookieService cookieService;

    public AuthResult login(String rawKey) {
        LoginResult result = authService.login(rawKey);
        ResponseCookie cookie = cookieService.build(result.token());
        return new AuthResult(cookie, new LoginResponse(result.role()));
    }

    public ResponseCookie logout() {
        return cookieService.clear();
    }
}