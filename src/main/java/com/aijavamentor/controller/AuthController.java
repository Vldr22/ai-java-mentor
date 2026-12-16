package com.aijavamentor.controller;

import com.aijavamentor.config.OpenApiConfig;
import com.aijavamentor.dto.CommonResponse;
import com.aijavamentor.dto.internal.AuthResult;
import com.aijavamentor.dto.request.LoginRequest;
import com.aijavamentor.dto.response.CurrentUserResponse;
import com.aijavamentor.facade.AuthFacade;
import com.aijavamentor.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
@Tag(name = OpenApiConfig.TAG_AUTH)
public class AuthController {

    private final AuthFacade authFacade;

    @Operation(summary = "Войти по ключу доступа",
            description = "Root-ключ даёт роль ADMIN, активный ключ из БД - USER")
    @ApiResponse(responseCode = "200", description = "Вход выполнен, токен установлен в cookie")
    @ApiResponse(responseCode = "401", description = "Неверный ключ доступа")
    @ApiResponse(responseCode = "429", description = "Превышен лимит попыток входа")
    @PostMapping("/login")
    public CommonResponse<CurrentUserResponse> login(@Valid @RequestBody LoginRequest request,
                                                     HttpServletResponse response) {
        AuthResult result = authFacade.login(request.key());
        response.addHeader(HttpHeaders.SET_COOKIE, result.cookie().toString());
        return CommonResponse.success(result.body());
    }

    @Operation(summary = "Узнать текущую роль",
            description = "Определяется по cookie: гостю отвечает DEMO")
    @ApiResponse(responseCode = "200", description = "Роль владельца запроса")
    @GetMapping("/me")
    public CommonResponse<CurrentUserResponse> currentUser(@AuthenticationPrincipal AuthenticatedUser user) {
        return CommonResponse.success(authFacade.currentUser(user));
    }

    @Operation(summary = "Выйти",
            description = "Очищает cookie и отзывает выданные токены владельца")
    @ApiResponse(responseCode = "204", description = "Выход выполнен, cookie очищена")
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal AuthenticatedUser user, HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, authFacade.logout(user).toString());
    }

}