package com.aijavamentor.service;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.repository.SessionRepository;
import com.aijavamentor.support.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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
    @DisplayName("setQuestionIds - записывает список вопросов в сессию")
    void setQuestionIds_shouldPersistQuestionIds() {
        // given
        String sessionId = persistedSession().getId();
        List<String> questionIds = List.of("q0", "q1", "q2");

        // when
        sessionService.setQuestionIds(sessionId, questionIds);

        // then
        Session saved = sessionRepository.findById(sessionId).orElseThrow();

        assertThat(saved.getQuestionIds()).isEqualTo(questionIds);
    }

    @Test
    @DisplayName("finishSession - проставляет время окончания и округлённый средний балл")
    void finishSession_shouldSetFinishedAtAndRoundedScore() {
        // given
        String sessionId = persistedSession().getId();

        // when
        Session finished = sessionService.finishSession(sessionId, 6.666);

        // then
        assertThat(finished.getFinishedAt()).isNotNull();
        assertThat(finished.getAverageScore()).isEqualTo(6.67);
    }

    @Test
    @DisplayName("incrementTotalQuestions - атомарно увеличивает счётчик при конкурентных вызовах")
    void incrementTotalQuestions_shouldIncrementAtomically_underConcurrency() throws InterruptedException {
        // given
        String sessionId = persistedSession().getId();
        int threads = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);

        // when - 20 потоков одновременно увеличивают счётчик
        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    start.await();
                    sessionService.incrementTotalQuestions(sessionId);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }
        start.countDown();
        done.await();
        executor.shutdown();

        // then - без потерянных обновлений
        Session session = sessionRepository.findById(sessionId).orElseThrow();
        assertThat(session.getTotalQuestions()).isEqualTo(threads);
    }

    private Session persistedSession() {
        return sessionRepository.save(TestData.session().build());
    }
}
