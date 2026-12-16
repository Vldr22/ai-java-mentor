package com.aijavamentor.service;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.client.AiClient;
import com.aijavamentor.client.resilience.DelegateAiClient;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.repository.QuestionRepository;
import com.aijavamentor.service.cache.QuestionCacheService;
import com.aijavamentor.service.cache.QuestionRankingService;
import com.aijavamentor.support.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("QuestionPoolService IT - пул вопросов на реальных Mongo и Redis")
class QuestionPoolServiceIT extends BaseIntegrationTest {

    private static final TopicName TOPIC = TopicName.OOP;
    private static final ContentType CONTENT = ContentType.THEORY;

    @MockitoBean
    @DelegateAiClient
    private AiClient aiClient;

    @Autowired
    private QuestionPoolService questionPoolService;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuestionCacheService questionCacheService;

    @Autowired
    private QuestionRankingService rankingService;

    @Test
    @DisplayName("ensureAvailable - при конкурентном доливе генерирует ровно один раз")
    void ensureAvailable_shouldGenerateOnce_underConcurrency() throws InterruptedException {
        // given - пустой пул, AI возвращает достаточно вопросов, чтобы долив больше не требовался
        List<String> batch = IntStream.rangeClosed(1, 15).mapToObj(i -> "вопрос " + i).toList();
        when(aiClient.generateQuestions(eq(TOPIC.name()), eq(CONTENT), anyInt())).thenReturn(batch);

        int threads = 2;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);

        // when - два потока одновременно доливают пул
        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    start.await();
                    questionPoolService.ensureAvailable(TOPIC, CONTENT, 5);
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

        // then - AI вызван один раз: второй поток под локом увидел уже наполненный пул
        verify(aiClient, times(1)).generateQuestions(eq(TOPIC.name()), eq(CONTENT), anyInt());
        assertThat(questionRepository.countByTopicNameAndContentType(TOPIC, CONTENT)).isEqualTo(batch.size());
    }

    @Test
    @DisplayName("deleteByTopic - удаляет вопросы из Mongo, кэша и рейтинга")
    void deleteByTopic_shouldRemoveQuestionsFromMongoCacheAndRanking() {
        // given
        Question question = questionRepository.save(TestData.question().build());
        questionCacheService.cache(question);
        rankingService.addQuestions(TOPIC.name(), CONTENT, Map.of(question.getId(), 0));

        // when
        questionPoolService.deleteByTopic(TOPIC, CONTENT);

        // then
        assertThat(questionRepository.countByTopicNameAndContentType(TOPIC, CONTENT)).isZero();
        assertThat(questionCacheService.get(question.getId())).isEmpty();
        assertThat(rankingService.isEmpty(TOPIC.name(), CONTENT)).isTrue();
    }
}
