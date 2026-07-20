package com.aijavamentor.service;

import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.properties.SessionLengthProperties;
import com.aijavamentor.repository.SessionRepository;
import com.aijavamentor.support.TestData;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("SessionService - управление сессиями обучения")
class SessionServiceTest {

    private static final Faker FAKER = new Faker();
    private static final int MAX_QUESTIONS = 5;

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private SessionLengthProperties sessionLengthProperties;

    @InjectMocks
    private SessionService sessionService;

    private String sessionId;
    private String ownerId;

    @BeforeEach
    void setUp() {
        sessionId = FAKER.internet().uuid();
        ownerId = FAKER.internet().uuid();
    }

    @Test
    @DisplayName("getSession - возвращает сессию когда она найдена у владельца")
    void getSession_shouldReturnSession_whenFound() {
        // given
        Session session = TestData.session().id(sessionId).ownerId(ownerId).build();
        when(sessionRepository.findByIdAndOwnerId(sessionId, ownerId)).thenReturn(Optional.of(session));

        // when
        Session result = sessionService.getSession(sessionId, ownerId);

        // then
        assertThat(result).isEqualTo(session);
    }

    @Test
    @DisplayName("getSession - бросает NotFound когда сессии нет у владельца")
    void getSession_shouldThrowNotFound_whenMissing() {
        // given
        when(sessionRepository.findByIdAndOwnerId(sessionId, ownerId)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> sessionService.getSession(sessionId, ownerId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("isSessionCompleted - true когда отвечено не меньше лимита вопросов")
    void isSessionCompleted_shouldReturnTrue_whenReachedMax() {
        // given
        Session session = sessionWithAnswered(MAX_QUESTIONS);
        when(sessionLengthProperties.maxQuestions(SessionLength.SHORT, ContentType.THEORY)).thenReturn(MAX_QUESTIONS);

        // when & then
        assertThat(sessionService.isSessionCompleted(session)).isTrue();
    }

    @Test
    @DisplayName("isSessionCompleted - false когда отвечено меньше лимита вопросов")
    void isSessionCompleted_shouldReturnFalse_whenBelowMax() {
        // given
        Session session = sessionWithAnswered(MAX_QUESTIONS - 1);
        when(sessionLengthProperties.maxQuestions(SessionLength.SHORT, ContentType.THEORY)).thenReturn(MAX_QUESTIONS);

        // when & then
        assertThat(sessionService.isSessionCompleted(session)).isFalse();
    }

    private Session sessionWithAnswered(int totalQuestions) {
        return TestData.session()
                .sessionLength(SessionLength.SHORT)
                .mode(LearningMode.QUIZ)
                .totalQuestions(totalQuestions)
                .build();
    }
}
