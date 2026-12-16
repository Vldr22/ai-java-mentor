package com.aijavamentor.service;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.domain.TopicStats;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.dto.internal.TopicStatsUpdate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TopicStatsService IT - агрегированная статистика в реальной Mongo")
class TopicStatsServiceIT extends BaseIntegrationTest {

    private static final String OWNER_ID = "owner-1";
    private static final TopicName TOPIC = TopicName.OOP;

    @Autowired
    private TopicStatsService topicStatsService;

    @Test
    @DisplayName("updateStats - создаёт запись при первом вызове")
    void updateStats_shouldCreateStats_whenFirstCall() {
        // when
        topicStatsService.updateStats(new TopicStatsUpdate(OWNER_ID, TOPIC, ContentType.THEORY, 5, 8.0));

        // then
        TopicStats stats = topicStatsService.getStats(OWNER_ID, TOPIC, ContentType.THEORY).orElseThrow();

        assertThat(stats.getOwnerId()).isEqualTo(OWNER_ID);
        assertThat(stats.getTopicName()).isEqualTo(TOPIC);
        assertThat(stats.getContentType()).isEqualTo(ContentType.THEORY);
        assertThat(stats.getTotalSessions()).isEqualTo(1);
        assertThat(stats.getTotalQuestions()).isEqualTo(5);
        assertThat(stats.getTotalScore()).isEqualTo(8.0);
        assertThat(stats.getLastPracticedAt()).isNotNull();
    }

    @Test
    @DisplayName("updateStats - накапливает суммы при повторных вызовах")
    void updateStats_shouldAccumulate_whenCalledAgain() {
        // when
        topicStatsService.updateStats(new TopicStatsUpdate(OWNER_ID, TOPIC, ContentType.THEORY, 5, 8.0));
        topicStatsService.updateStats(new TopicStatsUpdate(OWNER_ID, TOPIC, ContentType.THEORY, 3, 6.0));

        // then
        TopicStats stats = topicStatsService.getStats(OWNER_ID, TOPIC, ContentType.THEORY).orElseThrow();

        assertThat(stats.getTotalSessions()).isEqualTo(2);
        assertThat(stats.getTotalQuestions()).isEqualTo(8);
        assertThat(stats.getTotalScore()).isEqualTo(14.0);
    }

    @Test
    @DisplayName("updateStats - держит раздельную статистику по типу контента")
    void updateStats_shouldKeepSeparateStats_perContentType() {
        // when
        topicStatsService.updateStats(new TopicStatsUpdate(OWNER_ID, TOPIC, ContentType.THEORY, 5, 8.0));
        topicStatsService.updateStats(new TopicStatsUpdate(OWNER_ID, TOPIC, ContentType.CODE_REVIEW, 2, 7.0));

        // then
        TopicStats theory = topicStatsService.getStats(OWNER_ID, TOPIC, ContentType.THEORY).orElseThrow();
        TopicStats codeReview = topicStatsService.getStats(OWNER_ID, TOPIC, ContentType.CODE_REVIEW).orElseThrow();

        assertThat(theory.getTotalQuestions()).isEqualTo(5);
        assertThat(codeReview.getTotalQuestions()).isEqualTo(2);
    }
}
