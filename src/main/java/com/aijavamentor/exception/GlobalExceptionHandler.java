package com.aijavamentor.exception;

import com.aijavamentor.constants.ErrorMessages;
import com.aijavamentor.dto.CommonResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import com.anthropic.errors.AnthropicIoException;
import com.anthropic.errors.AnthropicServiceException;
import com.anthropic.errors.RateLimitException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;

import java.util.Objects;

/**
 * Глобальный обработчик исключений для REST API.
 * Перехватывает исключения из всех контроллеров и преобразует их
 * в унифицированный формат ответа {@link CommonResponse}.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ========== BUSINESS ==========
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public CommonResponse<Void> handleNotFound(ResourceNotFoundException e) {
        log.debug("Resource not found: {}", e.getMessage());
        return errorResponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(AiServiceException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public CommonResponse<Void> handleAiService(AiServiceException e) {
        log.error("AI service error: {}", e.getContext(), e);
        return errorResponse(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }

    @ExceptionHandler(AiParseException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public CommonResponse<Void> handleAiParse(AiParseException e) {
        log.error("AI parse error, type: {}", e.getParseType(), e);
        return errorResponse(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    }

    @ExceptionHandler(InsufficientQuestionsException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public CommonResponse<Void> handleInsufficientQuestions(InsufficientQuestionsException e) {
        log.debug("Insufficient questions — topic: {}, required: {}, available: {}",
                e.getTopicName(), e.getRequired(), e.getAvailable());
        return errorResponse(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(InvalidSessionStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public CommonResponse<Void> handleInvalidSessionState(InvalidSessionStateException e) {
        log.warn("Invalid session state: {}", e.getMessage());
        return errorResponse(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(DemoLimitExceededException.class)
    @ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
    public CommonResponse<Void> handleDemoLimitExceeded(DemoLimitExceededException e) {
        log.debug("Demo limit exceeded: {}", e.getMessage());
        return errorResponse(HttpStatus.TOO_MANY_REQUESTS, e.getMessage());
    }

    @ExceptionHandler(InvalidLearningRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResponse<Void> handleInvalidLearningRequest(InvalidLearningRequestException e) {
        log.debug("Invalid learning request: {}", e.getMessage());
        return errorResponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public CommonResponse<Void> handleInvalidCredentials(InvalidCredentialsException e) {
        log.debug("Invalid credentials");
        return errorResponse(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(InvalidDateRangeException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResponse<Void> handleInvalidDateRange(InvalidDateRangeException e) {
        log.debug("Invalid date range — start: {}, end: {}", e.getStartDate(), e.getEndDate());
        return errorResponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // ========== AI ==========
    @ExceptionHandler(RateLimitException.class)
    @ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
    public CommonResponse<Void> handleRateLimit(RateLimitException e) {
        log.warn("Anthropic rate limit exceeded: {}", e.getMessage());
        return errorResponse(HttpStatus.TOO_MANY_REQUESTS, ErrorMessages.AI_RATE_LIMIT);
    }

    @ExceptionHandler(AnthropicServiceException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public CommonResponse<Void> handleAnthropicService(AnthropicServiceException e) {
        log.error("Anthropic service error, status: {}", e.statusCode(), e);
        return errorResponse(HttpStatus.SERVICE_UNAVAILABLE, ErrorMessages.AI_SERVICE_CALL_FAILED + "Anthropic");
    }

    @ExceptionHandler(AnthropicIoException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public CommonResponse<Void> handleAnthropicIo(AnthropicIoException e) {
        log.error("Anthropic network error: {}", e.getMessage(), e);
        return errorResponse(HttpStatus.SERVICE_UNAVAILABLE, ErrorMessages.AI_NETWORK_ERROR);
    }

    @ExceptionHandler(BudgetExceededException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public CommonResponse<Void> handleBudgetExceeded(BudgetExceededException e) {
        log.debug("AI budget exceeded: {}", e.getMessage());
        return errorResponse(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }

    @ExceptionHandler(CallNotPermittedException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public CommonResponse<Void> handleCircuitOpen(CallNotPermittedException e) {
        log.warn("AI circuit breaker open, call rejected: {}", e.getMessage());
        return errorResponse(HttpStatus.SERVICE_UNAVAILABLE, ErrorMessages.AI_TEMPORARILY_UNAVAILABLE);
    }

    // ========== REQUEST ==========
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResponse<Void> handleMessageNotReadable(HttpMessageNotReadableException e) {
        log.debug("Message not readable: {}", e.getMessage());
        return errorResponse(HttpStatus.BAD_REQUEST, ErrorMessages.INVALID_REQUEST_BODY);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResponse<Void> handleMissingParameter(MissingServletRequestParameterException e) {
        log.debug("Missing required parameter: {}", e.getParameterName());
        return errorResponse(HttpStatus.BAD_REQUEST, ErrorMessages.MISSING_PARAMETER);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResponse<Void> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        String requiredType = Objects.requireNonNull(e.getRequiredType()).getSimpleName();
        log.debug("Type mismatch for parameter '{}': expected {}", e.getName(), requiredType);
        return errorResponse(HttpStatus.BAD_REQUEST, ErrorMessages.INVALID_PARAMETER_TYPE);
    }

    // ========== ROUTING ==========
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public CommonResponse<Void> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        log.debug("Method not supported: {}", e.getMethod());
        return errorResponse(HttpStatus.METHOD_NOT_ALLOWED, ErrorMessages.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public CommonResponse<Void> handleNoResourceFound(NoResourceFoundException e) {
        log.debug("No static resource: {}", e.getResourcePath());
        return errorResponse(HttpStatus.NOT_FOUND, ErrorMessages.RESOURCE_NOT_FOUND);
    }

    // ========== VALIDATION ==========
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResponse<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse(ErrorMessages.VALIDATION_FAILED);

        log.debug("Validation failed: {}", message);
        return errorResponse(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResponse<Void> handleConstraintViolation(ConstraintViolationException e) {
        String message = e.getConstraintViolations()
                .stream()
                .findFirst()
                .map(ConstraintViolation::getMessage)
                .orElse(ErrorMessages.VALIDATION_FAILED);

        log.debug("Constraint violation: {}", message);
        return errorResponse(HttpStatus.BAD_REQUEST, message);
    }

    // ========== CLIENT DISCONNECT ==========
    @ExceptionHandler(AsyncRequestNotUsableException.class)
    public void handleClientDisconnect(AsyncRequestNotUsableException e) {
        log.debug("Client disconnected during async response: {}", e.getMessage());
    }

    // ========== GENERAL ==========
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResponse<Void> handleIllegalArgument(IllegalArgumentException e) {
        log.debug("Invalid argument: {}", e.getMessage());
        return errorResponse(HttpStatus.BAD_REQUEST, ErrorMessages.INVALID_ARGUMENT);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public CommonResponse<Void> handleGeneral(Exception e) {
        log.error("Unexpected error", e);
        return errorResponse(HttpStatus.INTERNAL_SERVER_ERROR, ErrorMessages.INTERNAL_SERVER_ERROR);
    }

    // ========== HELPER ==========
    private CommonResponse<Void> errorResponse(HttpStatus status, String detail) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        return CommonResponse.error(problemDetail);
    }

}
