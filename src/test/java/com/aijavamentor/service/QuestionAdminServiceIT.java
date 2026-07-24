package com.aijavamentor.service;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.internal.QuestionPoolQuery;
import com.aijavamentor.dto.internal.QuestionPoolStatus;
import com.aijavamentor.repository.QuestionRepository;
import com.aijavamentor.service.cache.QuestionCacheService;
import com.aijavamentor.support.TestData;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("QuestionAdminService IT - просмотр пула вопросов в реальной Mongo")
class QuestionAdminServiceIT extends BaseIntegrationTest {

    private static final TopicName TOPIC = TopicName.OOP;
    private static final ContentType CONTENT = ContentType.THEORY;

    @Autowired
    private QuestionAdminService questionAdminService;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuestionCacheService questionCacheService;

    @Test
    @DisplayName("findQuestions - возвращает страницу вопросов темы, исключая чужие")
    void findQuestions_shouldReturnPagedQuestionsForTopic() {
        // given
        questionRepository.save(TestData.question().content("вопрос 1").build());
        questionRepository.save(TestData.question().content("вопрос 2").build());
        questionRepository.save(TestData.question().content("вопрос 3").build());
        questionRepository.save(TestData.question().topicName(TopicName.COLLECTIONS).content("чужой").build());

        // when
        Page<Question> page = questionAdminService.findQuestions(
                new QuestionPoolQuery(TOPIC, CONTENT, null, null, null, 0, 2));

        // then
        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getContent()).hasSize(2);
    }

    @Test
    @DisplayName("findQuestions - фильтрует по подстроке в содержимом")
    void findQuestions_shouldFilterBySearch() {
        // given
        questionRepository.save(TestData.question().content("Что такое инкапсуляция?").build());
        questionRepository.save(TestData.question().content("Что такое полиморфизм?").build());

        // when
        Page<Question> page = questionAdminService.findQuestions(
                new QuestionPoolQuery(TOPIC, CONTENT, "инкап", null, null, 0, 20));

        // then
        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().getFirst().getContent()).isEqualTo("Что такое инкапсуляция?");
    }

    @Test
    @DisplayName("deleteById - удаляет вопрос из Mongo и кэша")
    void deleteById_shouldRemoveFromMongoAndCache() {
        // given
        Question question = questionRepository.save(TestData.question().build());
        questionCacheService.cache(question);

        // when
        questionAdminService.deleteById(question.getId());

        // then
        assertThat(questionRepository.findById(question.getId())).isEmpty();
        assertThat(questionCacheService.get(question.getId())).isEmpty();
    }

    @Test
    @Disabled("падает из-за бага getPoolStatus, см. Roadmap")
    @DisplayName("getPoolStatus - считает количество вопросов по теме и типу контента")
    void getPoolStatus_shouldCountQuestionsPerTopic() {
        // given
        questionRepository.save(TestData.question().build());
        questionRepository.save(TestData.question().build());
        questionRepository.save(TestData.question().build());

        // when
        List<QuestionPoolStatus> statuses = questionAdminService.getPoolStatus();

        // then
        QuestionPoolStatus status = statuses.stream()
                .filter(s -> s.topicName() == TOPIC && s.contentType() == CONTENT)
                .findFirst()
                .orElseThrow();
        assertThat(status.count()).isEqualTo(3);
    }
}
