package com.aijavamentor.service.cache;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("QuestionRankingService IT - рейтинг вопросов в реальном Redis")
class QuestionRankingServiceIT extends BaseIntegrationTest {

    private static final String TOPIC = TopicName.OOP.name();
    private static final ContentType CONTENT = ContentType.THEORY;

    @Autowired
    private QuestionRankingService rankingService;

    @Test
    @DisplayName("getQuestionIdsForSession - возвращает наименее использованные первыми")
    void getQuestionIdsForSession_shouldReturnLeastUsedFirst() {
        // given
        rankingService.addQuestions(TOPIC, CONTENT, Map.of("q1", 5, "q2", 1, "q3", 3));

        // when
        List<String> ids = rankingService.getQuestionIdsForSession(TOPIC, CONTENT, 3);

        // then
        assertThat(ids).containsExactly("q2", "q3", "q1");
    }

    @Test
    @DisplayName("getQuestionIdsForSession - отдаёт не больше запрошенного количества")
    void getQuestionIdsForSession_shouldLimitToCount() {
        // given
        rankingService.addQuestions(TOPIC, CONTENT, Map.of("q1", 5, "q2", 1, "q3", 3));

        // when
        List<String> ids = rankingService.getQuestionIdsForSession(TOPIC, CONTENT, 2);

        // then
        assertThat(ids).containsExactly("q2", "q3");
    }

    @Test
    @DisplayName("incrementScore - поднимает вопрос вниз рейтинга при росте usedCount")
    void incrementScore_shouldReorder() {
        // given
        rankingService.addQuestions(TOPIC, CONTENT, Map.of("q1", 0, "q2", 1));

        // when
        rankingService.incrementScore(TOPIC, CONTENT, "q1");
        rankingService.incrementScore(TOPIC, CONTENT, "q1");

        // then
        List<String> ids = rankingService.getQuestionIdsForSession(TOPIC, CONTENT, 2);
        assertThat(ids).containsExactly("q2", "q1");
    }

    @Test
    @DisplayName("replace - полностью заменяет содержимое рейтинга")
    void replace_shouldSwapContents() {
        // given
        rankingService.addQuestions(TOPIC, CONTENT, Map.of("q1", 0));

        // when
        rankingService.replace(TOPIC, CONTENT, Map.of("q2", 0));

        // then
        List<String> ids = rankingService.getQuestionIdsForSession(TOPIC, CONTENT, 10);
        assertThat(ids).containsExactly("q2");
    }

    @Test
    @DisplayName("removeQuestion - удаляет один вопрос из рейтинга")
    void removeQuestion_shouldRemoveSingle() {
        // given
        rankingService.addQuestions(TOPIC, CONTENT, Map.of("q1", 0, "q2", 0));

        // when
        rankingService.removeQuestion(TOPIC, CONTENT, "q1");

        // then
        List<String> ids = rankingService.getQuestionIdsForSession(TOPIC, CONTENT, 10);
        assertThat(ids).containsExactly("q2");
    }
}
