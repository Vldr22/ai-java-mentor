package com.aijavamentor.streaming;

import com.aijavamentor.client.AiClient;
import com.aijavamentor.client.AiFeedbackRequest;
import com.aijavamentor.client.resilience.DelegateAiClient;
import com.aijavamentor.constants.ErrorMessages;
import com.aijavamentor.constants.SecurityConstants;
import com.aijavamentor.controller.BaseWebMvcTest;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.domain.enums.UserRole;
import com.aijavamentor.dto.internal.RequesterContext;
import com.aijavamentor.dto.request.QuizAnswerRequest;
import com.aijavamentor.dto.response.QuestionResponse;
import com.aijavamentor.dto.response.SessionResponse;
import com.aijavamentor.facade.LearningFacade;
import com.aijavamentor.repository.QuestionRepository;
import com.aijavamentor.security.JwtTokenService;
import com.aijavamentor.support.Fixtures;
import com.aijavamentor.support.TestData;
import jakarta.servlet.http.Cookie;
import net.datafaker.Faker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Формат кадров SSE на реальной цепочке контроллер -> фасад -> стример: обёртка куска,
 * признак завершения, вид ошибки. Мокается только внешняя граница - клиент модели.
 */
@DisplayName("AiFeedbackStreamer IT - формат кадров SSE")
class AiFeedbackStreamerIT extends BaseWebMvcTest {

    private static final Faker FAKER = new Faker();

    private static final String STREAM_PATH = "/api/v1/sessions/{sessionId}/answers/stream";
    private static final String VALID_FEEDBACK = "fixtures/feedback/valid-feedback.json";
    private static final String EVENT_COMPLETE = "event:complete";
    private static final String EVENT_ERROR = "event:error";

    @MockitoBean
    @DelegateAiClient
    private AiClient aiClient;

    @Autowired
    private LearningFacade learningFacade;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private JwtTokenService jwtTokenService;

    private final String ownerId = FAKER.internet().uuid();

    @Test
    @DisplayName("sendChunk - кусок едет в обёртке и сохраняет ведущий пробел")
    void sendChunk_shouldWrapChunk_keepingLeadingSpace() throws Exception {
        // given
        String chunkWithLeadingSpace = " " + FAKER.lorem().word();
        givenGeneratedChunks(chunkWithLeadingSpace);

        // when
        String body = streamAnswer();

        // then
        assertThat(body).contains(wrapped(chunkWithLeadingSpace));
    }

    @Test
    @DisplayName("sendCompleteEvent - завершение несёт признак того, пройдена ли сессия")
    void sendCompleteEvent_shouldReportSessionCompleted_whenGenerationFinished() throws Exception {
        // given
        givenGeneratedChunks(FAKER.lorem().word());

        // when
        String body = streamAnswer();

        // then
        assertThat(body).contains(EVENT_COMPLETE, "\"sessionCompleted\":false");
    }

    @Test
    @DisplayName("sendErrorEvent - отказ генерации приходит в общем формате ответа")
    void sendErrorEvent_shouldUseCommonResponse_whenGenerationFailed() throws Exception {
        // given
        when(aiClient.generateFeedbackStream(any(AiFeedbackRequest.class), any()))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException()));

        // when
        String body = streamAnswer();

        // then
        assertThat(body).contains(EVENT_ERROR, "problemDetail", ErrorMessages.INTERNAL_SERVER_ERROR);
    }

    private void givenGeneratedChunks(String... chunks) {
        when(aiClient.generateFeedbackStream(any(AiFeedbackRequest.class), any()))
                .thenAnswer(invocation -> {
                    Consumer<String> onChunk = invocation.getArgument(1);

                    for (String chunk : chunks) {
                        onChunk.accept(chunk);
                    }

                    return CompletableFuture.completedFuture(Fixtures.load(VALID_FEEDBACK));
                });
    }

    private String streamAnswer() throws Exception {
        String sessionId = startAndPrepare();
        QuestionResponse question = learningFacade.getNextQuestion(sessionId, ownerId);
        QuizAnswerRequest request = new QuizAnswerRequest(question.questionId(), FAKER.lorem().sentence());

        MvcResult result = mockMvc.perform(post(STREAM_PATH, sessionId)
                        .cookie(ownerCookie())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(request().asyncStarted())
                .andReturn();

        return mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
    }

    private String startAndPrepare() {
        saveQuestions(10);
        SessionResponse started = learningFacade.startSession(
                TopicName.OOP, LearningMode.QUIZ, SessionLength.SHORT, new RequesterContext(ownerId, UserRole.USER));
        learningFacade.prepareSession(started.sessionId(), ownerId);

        return started.sessionId();
    }

    private void saveQuestions(int count) {
        for (int i = 0; i < count; i++) {
            questionRepository.save(TestData.question().build());
        }
    }

    private Cookie ownerCookie() {
        return new Cookie(
                SecurityConstants.COOKIE_NAME,
                jwtTokenService.generateToken(ownerId, UserRole.USER)
        );
    }

    private String wrapped(String chunk) {
        return "{\"text\":\"" + chunk + "\"}";
    }
}
