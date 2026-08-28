package com.aijavamentor.security;

import com.aijavamentor.constants.ApiPaths;
import com.aijavamentor.constants.ErrorMessages;
import com.aijavamentor.domain.enums.UserRole;
import com.aijavamentor.dto.CommonResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * Ограничивает частоту запросов анонимных гостей (роль DEMO) по IP.
 * Попытки входа ({@code /auth/login}) считаются в отдельном, более строгом бакете.
 * Идёт после {@link JwtAuthenticationFilter} — роль уже должна быть в SecurityContext.
 * USER и ADMIN не ограничиваются.
 */
@Component
@RequiredArgsConstructor
public class IpRateLimitFilter extends OncePerRequestFilter {

    private static final Set<String> NOT_LIMITED_PATHS = Set.of(ApiPaths.CONFIG, ApiPaths.CURRENT_USER);

    private final RequestMatcher actuatorEndpoints = EndpointRequest.toAnyEndpoint();

    private final RateLimitService rateLimitService;
    private final ObjectMapper objectMapper;

    /**
     * Не считаем то, что не стоит денег: служебные эндпоинты и запросы конфигурации
     * и роли - они уходят на каждой загрузке страницы.
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return actuatorEndpoints.matches(request) || NOT_LIMITED_PATHS.contains(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (isDemoRequest() && !tryConsume(request)) {
            writeTooManyRequests(response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean tryConsume(HttpServletRequest request) {
        String ip = clientIp(request);

        if (isLoginRequest(request)) {
            return rateLimitService.tryConsumeLogin(ip);
        }

        return rateLimitService.tryConsume(ip);
    }

    private boolean isLoginRequest(HttpServletRequest request) {
        return ApiPaths.LOGIN.equals(request.getRequestURI());
    }

    private boolean isDemoRequest() {
        AuthenticatedUser user = (AuthenticatedUser) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
        return user.role() == UserRole.DEMO;
    }

    /**
     * IP без учёта прокси — nginx (X-Forwarded-For) появится в инфраструктурном эпике,
     * тогда сюда добавится доверенное чтение заголовка.
     */
    private String clientIp(HttpServletRequest request) {
        return request.getRemoteAddr();
    }

    private void writeTooManyRequests(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.TOO_MANY_REQUESTS, ErrorMessages.RATE_LIMIT_EXCEEDED);

        CommonResponse<Void> body = CommonResponse.error(problemDetail);
        objectMapper.writeValue(response.getWriter(), body);
    }
}