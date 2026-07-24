package com.aijavamentor.service.cache;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.domain.Question;
import com.aijavamentor.support.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("QuestionCacheService IT - кэш вопросов в реальном Redis")
class QuestionCacheServiceIT extends BaseIntegrationTest {

    @Autowired
    private QuestionCacheService questionCacheService;

    @Test
    @DisplayName("cache + get - вопрос переживает сериализацию в Redis и обратно")
    void cache_shouldRoundTripQuestion() {
        // given
        Question question = TestData.question().content("Что такое JVM?").build();

        // when
        questionCacheService.cache(question);
        Question cached = questionCacheService.get(question.getId()).orElseThrow();

        // then
        assertThat(cached.getId()).isEqualTo(question.getId());
        assertThat(cached.getContent()).isEqualTo("Что такое JVM?");
        assertThat(cached.getTopicName()).isEqualTo(question.getTopicName());
        assertThat(cached.getContentType()).isEqualTo(question.getContentType());
    }

    @Test
    @DisplayName("evict - удаляет вопрос из кэша")
    void evict_shouldRemoveFromCache() {
        // given
        Question question = TestData.question().build();
        questionCacheService.cache(question);

        // when
        questionCacheService.evict(question.getId());

        // then
        assertThat(questionCacheService.get(question.getId())).isEmpty();
    }
}
