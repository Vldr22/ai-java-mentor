package com.aijavamentor.facade;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.client.AiClient;
import com.aijavamentor.client.AiFeedbackRequest;
import com.aijavamentor.client.resilience.DelegateAiClient;
import com.aijavamentor.domain.TopicStats;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SelfEvaluation;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.domain.enums.UserRole;
import com.aijavamentor.dto.internal.RequesterContext;
import com.aijavamentor.dto.request.FlashcardAnswerRequest;
import com.aijavamentor.dto.request.QuizAnswerRequest;
import com.aijavamentor.dto.response.AnswerResponse;
import com.aijavamentor.dto.response.QuestionResponse;
import com.aijavamentor.dto.response.SessionResponse;
import com.aijavamentor.dto.response.SessionResultResponse;
import com.aijavamentor.repository.QuestionRepository;
import com.aijavamentor.service.SessionService;
import com.aijavamentor.service.TopicStatsService;
import com.aijavamentor.support.Fixtures;
import com.aijavamentor.support.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * End-to-end фасада: старт -> подготовка -> ответы -> финиш на реальной инфраструктуре.
 * FLASHCARD - балл из самооценки, QUIZ - из AI-фидбека (мокается завершённым future, сохранение синхронно).
 */
@DisplayName("LearningFacade IT - полный цикл обучения на реальной инфраструктуре")
class LearningFacadeIT extends BaseIntegrationTest {

    private static final String OWNER_ID = "owner-1";
    private static final TopicName TOPIC = TopicName.OOP;
    private static final String VALID_FEEDBACK = "fixtures/feedback/valid-feedback.json";

    @MockitoBean
    @DelegateAiClient
    private AiClient aiClient;

    @Autowired
    private LearningFacade learningFacade;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private TopicStatsService topicStatsService;

    @Test
    @DisplayName("FLASHCARD - синхронный цикл: средний балл из самооценки")
    void fullFlashcardCycle_shouldComputeAverageScore() {
        // given
        saveQuestions(12);
        RequesterContext requester = new RequesterContext(OWNER_ID, UserRole.USER);

        // when
        String sessionId = startAndPrepare(LearningMode.FLASHCARD, requester);

        boolean completed = false;
        while (!completed) {
            QuestionResponse next = learningFacade.getNextQuestion(sessionId, OWNER_ID);
            AnswerResponse answer = learningFacade.submitAnswer(
                    sessionId, new FlashcardAnswerRequest(next.questionId(), SelfEvaluation.KNOWN), OWNER_ID);
            completed = answer.sessionCompleted();
        }

        SessionResultResponse result = learningFacade.finishSession(sessionId, OWNER_ID);

        // then
        assertThat(result.averageScore()).isEqualTo(10.0);
        assertThat(result.answers()).isNotEmpty();
        assertThat(result.totalQuestions()).isEqualTo(result.answers().size());
    }

    @Test
    @DisplayName("QUIZ - стриминговый цикл: балл из AI-фидбека, статистика темы записана")
    void fullQuizStreamingCycle_shouldScoreFromFeedbackAndUpdateStats() {
        // given
        saveQuestions(10);

        when(aiClient.generateFeedbackStream(any(AiFeedbackRequest.class), any()))
                .thenReturn(CompletableFuture.completedFuture(Fixtures.load(VALID_FEEDBACK)));
        RequesterContext requester = new RequesterContext(OWNER_ID, UserRole.USER);

        // when
        String sessionId = startAndPrepare(LearningMode.QUIZ, requester);

        int questionCount = sessionService.getSession(sessionId, OWNER_ID).getQuestionIds().size();
        for (int i = 0; i < questionCount; i++) {
            QuestionResponse next = learningFacade.getNextQuestion(sessionId, OWNER_ID);
            learningFacade.submitAnswerStream(
                    sessionId,
                    new QuizAnswerRequest(next.questionId(), "мой ответ"), requester);
        }

        learningFacade.finishSession(sessionId, OWNER_ID);
        SessionResultResponse repeated = learningFacade.finishSession(sessionId, OWNER_ID);

        // then
        assertThat(repeated.averageScore()).isEqualTo(8.0);
        TopicStats stats = topicStatsService.getStats(OWNER_ID, TOPIC, ContentType.THEORY).orElseThrow();
        assertThat(stats.getTotalSessions()).isEqualTo(1);
        assertThat(stats.getTotalQuestions()).isEqualTo(questionCount);
    }

    private String startAndPrepare(LearningMode mode, RequesterContext requester) {
        SessionResponse started = learningFacade.startSession(TOPIC, mode, SessionLength.SHORT, requester);
        learningFacade.prepareSession(started.sessionId(), OWNER_ID);
        return started.sessionId();
    }

    private void saveQuestions(int count) {
        for (int i = 0; i < count; i++) {
            questionRepository.save(TestData.question().build());
        }
    }
}
