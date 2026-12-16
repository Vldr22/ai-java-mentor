package com.aijavamentor.service;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.SessionStatus;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.exception.InvalidSessionStateException;
import com.aijavamentor.repository.SessionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SessionService IT - создание и изменение сессии в реальной Mongo")
class SessionServiceIT extends BaseIntegrationTest {

    private static final String OWNER_ID = "owner-1";

    @Autowired
    private SessionService sessionService;

    @Autowired
    private SessionRepository sessionRepository;

    @Test
    @DisplayName("startSession - сохраняет сессию с переданными параметрами")
    void startSession_shouldPersistSession() {
        // when
        Session started = sessionService.startSession(TopicName.OOP, LearningMode.QUIZ, SessionLength.SHORT, OWNER_ID);

        // then
        Session saved = sessionRepository.findById(started.getId()).orElseThrow();

        assertThat(saved.getOwnerId()).isEqualTo(OWNER_ID);
        assertThat(saved.getTopicName()).isEqualTo(TopicName.OOP);
        assertThat(saved.getMode()).isEqualTo(LearningMode.QUIZ);
        assertThat(saved.getSessionLength()).isEqualTo(SessionLength.SHORT);
        assertThat(saved.getStartedAt()).isNotNull();
    }

    @Test
    @DisplayName("activateSession - активирует созданную сессию с выбранными вопросами")
    void activateSession_shouldAssignQuestionsAndActivate_whenSessionCreated() {
        // given
        Session session = sessionService.startSession(TopicName.OOP, LearningMode.QUIZ, SessionLength.SHORT, OWNER_ID);
        List<String> questionIds = List.of("q0", "q1", "q2");

        // when
        sessionService.activateSession(session.getId(), OWNER_ID, questionIds);

        // then
        Session saved = sessionRepository.findById(session.getId()).orElseThrow();

        assertThat(saved.getStatus()).isEqualTo(SessionStatus.ACTIVE);
        assertThat(saved.getQuestionIds()).isEqualTo(questionIds);
    }

    @Test
    @DisplayName("finishSession - повторное завершение сохраняет результат и время окончания")
    void finishSession_shouldPreserveResult_whenFinishedTwice() {
        // given
        Session created = sessionService.startSession(TopicName.OOP, LearningMode.QUIZ, SessionLength.SHORT, OWNER_ID);
        Session active = sessionService.activateSession(created.getId(), OWNER_ID, List.of("q0"));

        // when
        Session finished = sessionService.finishSession(active, 6.666);
        Session repeated = sessionService.finishSession(active, 9.0);

        // then
        assertThat(finished.getStatus()).isEqualTo(SessionStatus.FINISHED);
        assertThat(finished.getFinishedAt()).isNotNull();
        assertThat(finished.getAverageScore()).isEqualTo(6.67);
        assertThat(repeated.getFinishedAt()).isEqualTo(finished.getFinishedAt());
        assertThat(repeated.getAverageScore()).isEqualTo(finished.getAverageScore());
    }

    @Test
    @DisplayName("completeAnswer - конкурирующие вызовы засчитывают одну попытку только один раз")
    void completeAnswer_shouldAdvanceOnce_whenAttemptCompletedConcurrently() throws Exception {
        // given
        Session created = sessionService.startSession(TopicName.OOP, LearningMode.QUIZ, SessionLength.SHORT, OWNER_ID);
        Session active = sessionService.activateSession(created.getId(), OWNER_ID, List.of("q0"));
        Session processing = sessionService.beginAnswer(active, "q0");
        CyclicBarrier start = new CyclicBarrier(2);
        Callable<Boolean> complete = () -> {
            start.await(5, TimeUnit.SECONDS);
            try {
                sessionService.completeAnswer(processing);
                return true;
            } catch (InvalidSessionStateException conflict) {
                return false;
            }
        };

        // when
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            var attempts = executor.invokeAll(List.of(complete, complete), 10, TimeUnit.SECONDS);

            // then
            assertThat(List.of(attempts.getFirst().get(), attempts.getLast().get()))
                    .containsExactlyInAnyOrder(true, false);
            Session saved = sessionService.getSession(created.getId(), OWNER_ID);
            assertThat(saved.getTotalQuestions()).isEqualTo(1);
            assertThat(saved.getStatus()).isEqualTo(SessionStatus.ACTIVE);
            assertThat(saved.getProcessingId()).isNull();
            assertThat(saved.getProcessingStartedAt()).isNull();
        } finally {
            executor.shutdownNow();
        }
    }
}
