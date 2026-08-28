package com.aijavamentor.facade;

import com.aijavamentor.dto.internal.AuthResult;
import com.aijavamentor.dto.internal.LoginResult;
import com.aijavamentor.dto.response.CurrentUserResponse;
import com.aijavamentor.security.AuthenticatedUser;
import com.aijavamentor.security.CookieService;
import com.aijavamentor.security.TokenRevocationService;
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
    private final TokenRevocationService tokenRevocationService;

    public AuthResult login(String rawKey) {
        LoginResult result = authService.login(rawKey);
        ResponseCookie cookie = cookieService.build(result.token());
        return new AuthResult(cookie, new CurrentUserResponse(result.role()));
    }

    /**
     * Кто пришёл с этим запросом. Нужен фронту после перезагрузки страницы:
     * cookie помечена httpOnly, прочитать её и узнать роль он не может.
     */
    public CurrentUserResponse currentUser(AuthenticatedUser user) {
        return new CurrentUserResponse(user.role());
    }

    /**
     * Выход завершает все сессии владельца: токены, выпущенные раньше этого момента,
     * становятся недействительными.
     */
    public ResponseCookie logout(AuthenticatedUser user) {
        tokenRevocationService.revoke(user.ownerId());
        return cookieService.clear();
    }
}