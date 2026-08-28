package com.aijavamentor.dto.internal;

import com.aijavamentor.dto.response.CurrentUserResponse;
import org.springframework.http.ResponseCookie;

/**
 * Итог входа для контроллера: cookie с токеном (в заголовок) и тело ответа.
 */
public record AuthResult(
        ResponseCookie cookie,
        CurrentUserResponse body
) {
}