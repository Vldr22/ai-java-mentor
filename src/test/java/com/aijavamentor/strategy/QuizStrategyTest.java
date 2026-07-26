package com.aijavamentor.strategy;

import com.aijavamentor.client.AiFeedbackRequest;
import com.aijavamentor.client.tool.FeedbackParser;
import com.aijavamentor.domain.AiFeedback;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.dto.request.QuizAnswerRequest;
import com.aijavamentor.exception.InvalidLearningRequestException;
import com.aijavamentor.service.AnswerService;
import com.aijavamentor.support.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("QuizStrategy - режим QUIZ (AI-оценка через стриминг)")
class QuizStrategyTest {

    private static final String ANSWER_TEXT = "ответ";

    @Mock
    private FeedbackParser feedbackParser;

    @Mock
    private AnswerService answerService;

    @InjectMocks
    private QuizStrategy quizStrategy;

    @Test
    @DisplayName("process - отклоняет синхронный путь (режим только стриминговый)")
    void process_shouldThrow_whenCalledSynchronously() {
        // given
        QuizAnswerRequest request = new QuizAnswerRequest("q1", ANSWER_TEXT);

        // when & then
        assertThatThrownBy(() -> quizStrategy.process(request, question(), session()))
                .isInstanceOf(InvalidLearningRequestException.class);
    }

    @Test
    @DisplayName("processStreamed - парсит фидбек, проставляет балл и сохраняет ответ")
    void processStreamed_shouldParseSaveAndScore() {
        // given
        QuizAnswerRequest request = new QuizAnswerRequest("q1", ANSWER_TEXT);
        AiFeedback feedback = new AiFeedback(8, "фидбек", List.of());
        when(feedbackParser.parseFeedback("json")).thenReturn(feedback);
        when(answerService.save(any(Answer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        Answer result = quizStrategy.processStreamed(request, question(), session(), "json");

        // then
        assertThat(result.getScore()).isEqualTo(8);
        assertThat(result.getUserAnswer()).isEqualTo(ANSWER_TEXT);
        assertThat(result.getAiFeedback()).isEqualTo(feedback);
        assertThat(result.getMode()).isEqualTo(LearningMode.QUIZ);
    }

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {
            "7,    7",
            "null, 0"
    })
    @DisplayName("answerScore - балл из фидбека или 0")
    void answerScore_shouldReturnScoreOrZero(Integer score, int expected) {
        // given
        Answer answer = Answer.builder().score(score).build();

        // when & then
        assertThat(quizStrategy.answerScore(answer)).isEqualTo(expected);
    }

    @Test
    @DisplayName("toFeedbackRequest - собирает запрос с текстом вопроса, ответом и типом THEORY")
    void toFeedbackRequest_shouldBuildRequest_withTheoryContentType() {
        // given
        QuizAnswerRequest request = new QuizAnswerRequest("q1", ANSWER_TEXT);

        // when
        AiFeedbackRequest result = quizStrategy.toFeedbackRequest(request, question());

        // then
        assertThat(result.question()).isEqualTo("текст вопроса");
        assertThat(result.userAnswer()).isEqualTo(ANSWER_TEXT);
        assertThat(result.contentType()).isEqualTo(ContentType.THEORY);
    }

    private Question question() {
        return TestData.question().content("текст вопроса").build();
    }

    private Session session() {
        return TestData.session().build();
    }
}
