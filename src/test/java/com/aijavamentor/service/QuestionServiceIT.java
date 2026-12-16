package com.aijavamentor.service;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.internal.QuestionStatsUpdate;
import com.aijavamentor.repository.QuestionRepository;
import com.aijavamentor.service.cache.QuestionCacheService;
import com.aijavamentor.support.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Порог эталонного ответа (exemplary-min-score) из application.yml = 8: балл не ниже 8 сохраняет ответ
 * как эталонный, ниже - нет.
 */
@DisplayName("QuestionService IT - статистика вопроса и cache-aside")
class QuestionServiceIT extends BaseIntegrationTest {

    private static final TopicName TOPIC = TopicName.OOP;
    private static final ContentType CONTENT = ContentType.THEORY;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuestionCacheService questionCacheService;

    @Test
    @DisplayName("updateQuestionStats - увеличивает usedCount и bestScore, без эталонного ответа ниже порога")
    void updateQuestionStats_shouldIncrementUsedCountAndBestScore() {
        // given
        String questionId = questionRepository.save(TestData.question().build()).getId();

        // when
        questionService.updateQuestionStats(new QuestionStatsUpdate(
                questionId, TOPIC.name(), CONTENT, 6, "ответ"));

        // then
        Question after = questionRepository.findById(questionId).orElseThrow();

        assertThat(after.getUsedCount()).isEqualTo(1);
        assertThat(after.getBestScore()).isEqualTo(6);
        assertThat(after.getLastUsedAt()).isNotNull();
        assertThat(after.getBestAnswer()).isNull();
    }

    @Test
    @DisplayName("updateQuestionStats - сохраняет эталонный ответ когда балл не ниже порога")
    void updateQuestionStats_shouldSetBestAnswer_whenScoreExemplary() {
        // given
        String questionId = questionRepository.save(TestData.question().build()).getId();

        // when
        questionService.updateQuestionStats(
                new QuestionStatsUpdate(questionId, TOPIC.name(), CONTENT, 9, "эталонный ответ"));

        // then
        Question after = questionRepository.findById(questionId).orElseThrow();

        assertThat(after.getBestScore()).isEqualTo(9);
        assertThat(after.getBestAnswer()).isEqualTo("эталонный ответ");
    }

    @Test
    @DisplayName("updateQuestionStats - не перезаписывает эталонный ответ баллом не выше прежнего лучшего")
    void updateQuestionStats_shouldKeepBestAnswer_whenScoreNotHigher() {
        // given
        String questionId = questionRepository.save(
                TestData.question().bestScore(9).bestAnswer("первый эталон").build()).getId();

        // when
        questionService.updateQuestionStats(new QuestionStatsUpdate(questionId, TOPIC.name(), CONTENT, 8, "второй ответ"));

        // then
        Question after = questionRepository.findById(questionId).orElseThrow();
        assertThat(after.getBestScore()).isEqualTo(9);
        assertThat(after.getBestAnswer()).isEqualTo("первый эталон");
    }

    @Test
    @DisplayName("updateQuestionStats - инвалидирует кэш вопроса после фиксации статистики")
    void updateQuestionStats_shouldEvictCachedQuestion() {
        // given
        Question question = questionRepository.save(TestData.question().build());
        questionCacheService.cache(question);

        // when
        questionService.updateQuestionStats(new QuestionStatsUpdate(
                question.getId(), TOPIC.name(), CONTENT, 9, "эталонный ответ"));

        // then - слушатель AFTER_COMMIT убрал устаревший объект из кэша
        assertThat(questionCacheService.get(question.getId())).isEmpty();
    }

    @Test
    @DisplayName("getQuestionById - берёт вопрос из Mongo при промахе кэша")
    void getQuestionById_shouldReturnFromMongo_whenCacheMiss() {
        // given
        String questionId = questionRepository.save(TestData.question().build()).getId();

        // when
        Question result = questionService.getQuestionById(questionId);

        // then
        assertThat(result.getId()).isEqualTo(questionId);
    }

    @Test
    @DisplayName("getQuestionById - берёт вопрос из кэша, не обращаясь в Mongo")
    void getQuestionById_shouldReturnFromCache_whenCached() {
        // given
        Question cached = TestData.question().build();
        questionCacheService.cache(cached);

        // when
        Question result = questionService.getQuestionById(cached.getId());

        // then
        assertThat(result.getId()).isEqualTo(cached.getId());
    }
}
