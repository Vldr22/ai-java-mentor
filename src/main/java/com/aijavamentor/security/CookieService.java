package com.aijavamentor.security;

import com.aijavamentor.constants.SecurityConstants;
import com.aijavamentor.properties.SecurityProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;

/**
 * Сборка, очистка и чтение JWT-cookie.
 */
@Service
@RequiredArgsConstructor
public class CookieService {

    private final SecurityProperties securityProperties;

    public ResponseCookie build(String token) {
        return baseCookie(token, securityProperties.jwt().ttl());
    }

    public void set(HttpServletResponse response, String token) {
        response.addHeader(HttpHeaders.SET_COOKIE, build(token).toString());
    }

    public ResponseCookie clear() {
        return baseCookie("", Duration.ZERO);
    }

    public Optional<String> extractToken(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return Optional.empty();
        }

        return Arrays.stream(request.getCookies())
                .filter(cookie -> SecurityConstants.COOKIE_NAME.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }

    private ResponseCookie baseCookie(String value, Duration maxAge) {
        return ResponseCookie.from(SecurityConstants.COOKIE_NAME, value)
                .httpOnly(true)
                .secure(securityProperties.cookieSecure())
                .sameSite(SecurityConstants.COOKIE_SAME_SITE)
                .path("/")
                .maxAge(maxAge)
                .build();
    }
}