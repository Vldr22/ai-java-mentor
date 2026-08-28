package com.aijavamentor.config;

import com.aijavamentor.constants.ApiPaths;
import com.aijavamentor.domain.enums.UserRole;
import com.aijavamentor.security.IpRateLimitFilter;
import com.aijavamentor.security.JwtAuthenticationFilter;
import com.aijavamentor.security.SecurityExceptionHandler;
import lombok.RequiredArgsConstructor;

import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.RequestMatcher;

/**
 * Конфигурация безопасности
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final RequestMatcher HEALTH_ENDPOINT = EndpointRequest.to(HealthEndpoint.class);
    private static final RequestMatcher ACTUATOR_ENDPOINTS = EndpointRequest.toAnyEndpoint();

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final IpRateLimitFilter ipRateLimitFilter;
    private final SecurityExceptionHandler securityExceptionHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s ->
                        s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HEALTH_ENDPOINT).permitAll()
                        .requestMatchers(ACTUATOR_ENDPOINTS).hasAuthority(UserRole.ADMIN.getAuthority())
                        .requestMatchers(ApiPaths.ADMIN).hasAuthority(UserRole.ADMIN.getAuthority())
                        .anyRequest().permitAll())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(ipRateLimitFilter, JwtAuthenticationFilter.class)
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(securityExceptionHandler)
                        .accessDeniedHandler(securityExceptionHandler))
                .build();
    }
}