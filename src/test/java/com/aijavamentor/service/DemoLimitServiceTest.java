package com.aijavamentor.service;

import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.exception.DemoLimitExceededException;
import com.aijavamentor.exception.InvalidLearningRequestException;
import com.aijavamentor.properties.DemoLimitProperties;
import com.aijavamentor.repository.AnswerRepository;
import com.aijavamentor.repository.SessionRepository;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("DemoLimitService - лимиты роли DEMO")
class DemoLimitServiceTest {

    private static final Faker FAKER = new Faker();
    private static final int MAX_SESSIONS = 2;
    private static final int MAX_ANSWERS = 10;

    @Mock
    private DemoLimitProperties demoLimitProperties;

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private AnswerRepository answerRepository;

    @InjectMocks
    private DemoLimitService demoLimitService;

    private String ownerId;

    @BeforeEach
    void setUp() {
        ownerId = FAKER.internet().uuid();
    }

    @Test
    @DisplayName("enforceSessionLimit - бросает исключение когда лимит сессий достигнут")
    void enforceSessionLimit_shouldThrow_whenLimitReached() {
        // given
        when(demoLimitProperties.maxSessionsPerMode()).thenReturn(MAX_SESSIONS);
        when(sessionRepository.countByOwnerIdAndMode(ownerId, LearningMode.QUIZ)).thenReturn((long) MAX_SESSIONS);

        // when & then
        assertThatThrownBy(() -> demoLimitService.enforceSessionLimit(ownerId, LearningMode.QUIZ))
                .isInstanceOf(DemoLimitExceededException.class);
    }

    @Test
    @DisplayName("enforceSessionLimit - пропускает когда число сессий ниже лимита")
    void enforceSessionLimit_shouldPass_whenBelowLimit() {
        // given
        when(demoLimitProperties.maxSessionsPerMode()).thenReturn(MAX_SESSIONS);
        when(sessionRepository.countByOwnerIdAndMode(ownerId, LearningMode.QUIZ)).thenReturn(0L);

        // when & then
        assertThatNoException()
                .isThrownBy(() -> demoLimitService.enforceSessionLimit(ownerId, LearningMode.QUIZ));
    }

    @Test
    @DisplayName("enforceSessionLength - бросает исключение когда длина не SHORT")
    void enforceSessionLength_shouldThrow_whenNotShort() {
        // when & then
        assertThatThrownBy(() -> demoLimitService.enforceSessionLength(SessionLength.MEDIUM))
                .isInstanceOf(InvalidLearningRequestException.class);
    }

    @Test
    @DisplayName("enforceSessionLength - пропускает когда длина SHORT")
    void enforceSessionLength_shouldPass_whenShort() {
        // when & then
        assertThatNoException()
                .isThrownBy(() -> demoLimitService.enforceSessionLength(SessionLength.SHORT));
    }

    @Test
    @DisplayName("enforceAnswerLimit - бросает исключение когда лимит вопросов достигнут")
    void enforceAnswerLimit_shouldThrow_whenLimitReached() {
        // given
        when(demoLimitProperties.maxQuestions()).thenReturn(Map.of(LearningMode.QUIZ, MAX_ANSWERS));
        when(answerRepository.countByOwnerIdAndMode(ownerId, LearningMode.QUIZ)).thenReturn((long) MAX_ANSWERS);

        // when & then
        assertThatThrownBy(() -> demoLimitService.enforceAnswerLimit(ownerId, LearningMode.QUIZ))
                .isInstanceOf(DemoLimitExceededException.class);
    }

    @Test
    @DisplayName("enforceAnswerLimit - пропускает когда число ответов ниже лимита")
    void enforceAnswerLimit_shouldPass_whenBelowLimit() {
        // given
        when(demoLimitProperties.maxQuestions()).thenReturn(Map.of(LearningMode.QUIZ, MAX_ANSWERS));
        when(answerRepository.countByOwnerIdAndMode(ownerId, LearningMode.QUIZ)).thenReturn(0L);

        // when & then
        assertThatNoException()
                .isThrownBy(() -> demoLimitService.enforceAnswerLimit(ownerId, LearningMode.QUIZ));
    }

    @Test
    @DisplayName("enforceAnswerLimit - пропускает без обращения к базе когда у режима нет лимита вопросов")
    void enforceAnswerLimit_shouldPass_whenModeHasNoLimit() {
        // given
        when(demoLimitProperties.maxQuestions()).thenReturn(Map.of());

        // when & then
        assertThatNoException()
                .isThrownBy(() -> demoLimitService.enforceAnswerLimit(ownerId, LearningMode.QUIZ));
        verify(answerRepository, never()).countByOwnerIdAndMode(ownerId, LearningMode.QUIZ);
    }
}
