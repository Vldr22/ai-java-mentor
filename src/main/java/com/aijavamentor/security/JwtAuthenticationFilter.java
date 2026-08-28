package com.aijavamentor.security;

import com.aijavamentor.constants.ApiPaths;
import com.aijavamentor.constants.OwnerConstants;
import com.aijavamentor.domain.enums.UserRole;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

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
    private final TokenRevocationService tokenRevocationService;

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

    /**
     * Отозванный владелец приравнивается к гостю. Токен на исходе продлевается, чтобы активный
     * владелец не выпал в гостя посреди работы; на выходе не продлевается - cookie тут же гасится.
     */
    private AuthenticatedUser resolveUser(HttpServletRequest request, HttpServletResponse response) {
        Optional<Claims> verified = cookieService.extractToken(request)
                .flatMap(jwtTokenService::verifyToken);

        if (verified.isEmpty()) {
            return issueGuest(response);
        }

        Claims claims = verified.get();
        AuthenticatedUser user = jwtTokenService.extractUser(claims);

        if (tokenRevocationService.isRevoked(user.ownerId(), claims.getIssuedAt().toInstant())) {
            return issueGuest(response);
        }

        if (!isLogoutRequest(request)) {
            jwtTokenService.renew(claims).ifPresent(token -> cookieService.set(response, token));
        }

        return user;
    }

    private boolean isLogoutRequest(HttpServletRequest request) {
        return ApiPaths.LOGOUT.equals(request.getRequestURI());
    }

    /**
     * Выдаёт анонимному визитёру уникальную гостевую identity: создаёт DEMO-токен и ставит cookie,
     * чтобы дальнейшие запросы попадали в его собственную область данных.
     */
    private AuthenticatedUser issueGuest(HttpServletResponse response) {
        String ownerId = OwnerConstants.guestOwnerId();
        cookieService.set(response, jwtTokenService.generateToken(ownerId, UserRole.DEMO));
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