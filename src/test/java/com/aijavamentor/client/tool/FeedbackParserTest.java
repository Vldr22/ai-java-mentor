package com.aijavamentor.client.tool;

import com.aijavamentor.domain.AiFeedback;
import com.aijavamentor.domain.enums.ExplanationType;
import com.aijavamentor.exception.AiParseException;
import com.aijavamentor.support.Fixtures;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("FeedbackParser - разбор JSON AI-фидбека в домен")
class FeedbackParserTest {

    private static final String VALID_FEEDBACK = "fixtures/feedback/valid-feedback.json";
    private static final String TRUNCATED_FEEDBACK = "fixtures/feedback/truncated-feedback.json";

    private final FeedbackParser feedbackParser = new FeedbackParser(new ObjectMapper());

    @Test
    @DisplayName("parseFeedback - разбирает корректный JSON в AiFeedback")
    void parseFeedback_shouldReturnFeedback_whenValidJson() {
        // given
        String json = Fixtures.load(VALID_FEEDBACK);

        // when
        AiFeedback result = feedbackParser.parseFeedback(json);

        // then
        assertThat(result.score()).isEqualTo(8);
        assertThat(result.feedback()).isEqualTo("Хороший ответ");
        assertThat(result.explanation()).hasSize(1);
        assertThat(result.explanation().getFirst().type()).isEqualTo(ExplanationType.TEXT);
        assertThat(result.explanation().getFirst().content()).isEqualTo("Пояснение");
    }

    @Test
    @DisplayName("parseFeedback - на оборванном JSON возвращает балл, оценку и дочитанные блоки")
    void parseFeedback_shouldRecoverCompletedFields_whenTruncated() {
        // given
        String json = Fixtures.load(TRUNCATED_FEEDBACK);

        // when
        AiFeedback result = feedbackParser.parseFeedback(json);

        // then
        assertThat(result.score()).isEqualTo(7);
        assertThat(result.feedback()).isEqualTo("Неполный ответ");
        assertThat(result.explanation()).hasSize(1);
        assertThat(result.explanation().getFirst().content()).isEqualTo("Первый блок");
    }

    @Test
    @DisplayName("parseFeedback - бросает AiParseException когда оборвано на балле")
    void parseFeedback_shouldThrow_whenScoreUnreadable() {
        // given
        String json = "{\"score\":";

        // when & then
        assertThatThrownBy(() -> feedbackParser.parseFeedback(json))
                .isInstanceOf(AiParseException.class);
    }

    @Test
    @DisplayName("parseFeedback - бросает AiParseException на некорректном JSON")
    void parseFeedback_shouldThrow_whenInvalidJson() {
        // given
        String json = "{ не валидный json";

        // when & then
        assertThatThrownBy(() -> feedbackParser.parseFeedback(json))
                .isInstanceOf(AiParseException.class);
    }
}
