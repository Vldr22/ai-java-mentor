package com.aijavamentor.security;

import com.aijavamentor.constants.OwnerConstants;
import com.aijavamentor.domain.enums.UserRole;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Определяет владельца запроса по JWT из cookie и кладёт его в SecurityContext.
 * Нет валидного токена — визитёру выдаётся гостевая DEMO-identity (уникальный ownerId + cookie),
 * чтобы у каждого анонима была своя изолированная область данных.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenService jwtTokenService;
    private final CookieService cookieService;
    private final TokenBlacklistService tokenBlacklistService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        authenticate(resolveUser(request, response));

        try {
            filterChain.doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private AuthenticatedUser resolveUser(HttpServletRequest request, HttpServletResponse response) {
        return cookieService.extractToken(request)
                .flatMap(jwtTokenService::verifyToken)
                .map(claims -> new AuthenticatedUser(
                        jwtTokenService.extractOwnerId(claims),
                        jwtTokenService.extractRole(claims)))
                .filter(user -> !tokenBlacklistService.isBlacklisted(user.ownerId()))
                .orElseGet(() -> issueGuest(response));
    }

    /**
     * Выдаёт анонимному визитёру уникальную гостевую identity: создаёт DEMO-токен и ставит cookie,
     * чтобы дальнейшие запросы попадали в его собственную область данных.
     */
    private AuthenticatedUser issueGuest(HttpServletResponse response) {
        String ownerId = OwnerConstants.guestOwnerId();
        String token = jwtTokenService.generateToken(ownerId, UserRole.DEMO);
        response.addHeader(HttpHeaders.SET_COOKIE, cookieService.build(token).toString());
        return new AuthenticatedUser(ownerId, UserRole.DEMO);
    }

    private void authenticate(AuthenticatedUser user) {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                user,
                null,
                List.of(new SimpleGrantedAuthority(user.role().getAuthority()))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}