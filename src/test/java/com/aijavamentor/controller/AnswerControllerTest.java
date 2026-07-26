package com.aijavamentor.controller;

import com.aijavamentor.constants.OwnerConstants;
import com.aijavamentor.domain.enums.ApiResponseStatus;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SelfEvaluation;
import com.aijavamentor.domain.enums.UserRole;
import com.aijavamentor.dto.internal.RequesterContext;
import com.aijavamentor.dto.request.FlashcardAnswerRequest;
import com.aijavamentor.dto.request.QuizAnswerRequest;
import com.aijavamentor.dto.request.SubmitAnswerRequest;
import com.aijavamentor.dto.response.AnswerResponse;
import com.aijavamentor.exception.InvalidLearningRequestException;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.facade.LearningFacade;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("AnswerController - веб-фрагмент (фасад замокан, security реальная)")
class AnswerControllerTest extends BaseWebMvcTest {

    private static final String ANSWERS_PATH = "/api/v1/sessions/{sessionId}/answers";
    private static final String STREAM_PATH = ANSWERS_PATH + "/stream";

    @MockitoBean
    private LearningFacade learningFacade;

    @Test
    @DisplayName("POST /answers - валидный FLASHCARD-ответ сохраняется и возвращает 201")
    void submitAnswer_validFlashcard_returnsCreated() throws Exception {
        // given
        String sessionId = "session-1";
        String answerId = "answer-1";
        FlashcardAnswerRequest request = new FlashcardAnswerRequest("q-1", SelfEvaluation.KNOWN);
        AnswerResponse response = new AnswerResponse(answerId, null, null, SelfEvaluation.KNOWN, false);

        when(learningFacade.submitAnswer(any(), any(), any())).thenReturn(response);

        // when & then
        mockMvc.perform(post(ANSWERS_PATH, sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(ApiResponseStatus.SUCCESS.name()))
                .andExpect(jsonPath("$.data.answerId").value(answerId))
                .andExpect(jsonPath("$.data.selfEvaluation").value(SelfEvaluation.KNOWN.name()));
    }

    @Test
    @DisplayName("POST /answers - невалидное тело (нет самооценки) даёт 400")
    void submitAnswer_missingSelfEvaluation_returnsBadRequest() throws Exception {
        // given
        FlashcardAnswerRequest request = new FlashcardAnswerRequest("q-1", null);

        // when & then
        mockMvc.perform(post(ANSWERS_PATH, "session-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.BAD_REQUEST.value()));
    }

    @Test
    @DisplayName("POST /answers - режим ответа не совпадает с сессией даёт 400")
    void submitAnswer_modeMismatch_returnsBadRequest() throws Exception {
        // given
        FlashcardAnswerRequest request = new FlashcardAnswerRequest("q-1", SelfEvaluation.KNOWN);
        when(learningFacade.submitAnswer(any(), any(), any()))
                .thenThrow(InvalidLearningRequestException.modeMismatch(LearningMode.QUIZ, LearningMode.FLASHCARD));

        // when & then
        mockMvc.perform(post(ANSWERS_PATH, "session-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.BAD_REQUEST.value()));
    }

    @Test
    @DisplayName("POST /answers - несуществующий вопрос даёт 404")
    void submitAnswer_questionNotFound_returnsNotFound() throws Exception {
        // given
        String questionId = "missing";
        FlashcardAnswerRequest request = new FlashcardAnswerRequest(questionId, SelfEvaluation.KNOWN);
        when(learningFacade.submitAnswer(any(), any(), any()))
                .thenThrow(ResourceNotFoundException.questionById(questionId));

        // when & then
        mockMvc.perform(post(ANSWERS_PATH, "session-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.NOT_FOUND.value()));
    }

    @Test
    @DisplayName("POST /answers/stream - валидный QUIZ-ответ открывает SSE-поток (200, text/event-stream)")
    void submitAnswerStream_validQuiz_opensEventStream() throws Exception {
        // given
        QuizAnswerRequest request = new QuizAnswerRequest("q-1", "мой ответ");
        SseEmitter emitter = new SseEmitter();
        when(learningFacade.submitAnswerStream(any(), any(), any())).thenReturn(emitter);

        // when
        MvcResult result = mockMvc.perform(post(STREAM_PATH, "session-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(request().asyncStarted())
                .andReturn();
        emitter.complete();

        // then
        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM));
    }

    @Test
    @DisplayName("POST /answers/stream - режим не поддерживает стриминг даёт 400")
    void submitAnswerStream_streamingNotSupported_returnsBadRequest() throws Exception {
        // given
        QuizAnswerRequest request = new QuizAnswerRequest("q-1", "мой ответ");
        when(learningFacade.submitAnswerStream(any(), any(), any()))
                .thenThrow(InvalidLearningRequestException.streamingNotSupported(LearningMode.FLASHCARD));

        // when & then
        mockMvc.perform(post(STREAM_PATH, "session-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.BAD_REQUEST.value()));
    }

    @Test
    @DisplayName("POST /answers/stream - id сессии, ответ и владелец из токена пробрасываются в фасад без искажений")
    void submitAnswerStream_forwardsRequestAndRequesterToFacade() throws Exception {
        // given
        String sessionId = "session-1";
        QuizAnswerRequest request = new QuizAnswerRequest("q-1", "мой ответ");
        SseEmitter emitter = new SseEmitter();
        when(learningFacade.submitAnswerStream(any(), any(), any())).thenReturn(emitter);

        // when
        mockMvc.perform(post(STREAM_PATH, sessionId)
                        .cookie(adminCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(request().asyncStarted());
        emitter.complete();

        // then
        ArgumentCaptor<String> sessionIdCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<SubmitAnswerRequest> requestCaptor = ArgumentCaptor.forClass(SubmitAnswerRequest.class);
        ArgumentCaptor<RequesterContext> requesterCaptor = ArgumentCaptor.forClass(RequesterContext.class);
        verify(learningFacade).submitAnswerStream(
                sessionIdCaptor.capture(), requestCaptor.capture(), requesterCaptor.capture());

        assertThat(sessionIdCaptor.getValue()).isEqualTo(sessionId);
        assertThat(requestCaptor.getValue().questionId()).isEqualTo("q-1");
        assertThat(requesterCaptor.getValue().ownerId()).isEqualTo(OwnerConstants.ADMIN);
        assertThat(requesterCaptor.getValue().role()).isEqualTo(UserRole.ADMIN);
    }

    @Test
    @DisplayName("POST /answers/stream - разомкнутая цепь circuit breaker даёт 503")
    void submitAnswerStream_circuitOpen_returnsServiceUnavailable() throws Exception {
        // given
        QuizAnswerRequest request = new QuizAnswerRequest("q-1", "мой ответ");
        CircuitBreaker breaker = CircuitBreaker.ofDefaults("test");
        breaker.transitionToOpenState();
        when(learningFacade.submitAnswerStream(any(), any(), any()))
                .thenThrow(CallNotPermittedException.createCallNotPermittedException(breaker));

        // when & then
        mockMvc.perform(post(STREAM_PATH, "session-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.problemDetail.status").value(HttpStatus.SERVICE_UNAVAILABLE.value()));
    }
}
