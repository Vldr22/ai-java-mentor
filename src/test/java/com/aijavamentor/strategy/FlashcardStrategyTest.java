package com.aijavamentor.strategy;

import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SelfEvaluation;
import com.aijavamentor.dto.request.FlashcardAnswerRequest;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("FlashcardStrategy - режим FLASHCARD (самооценка)")
class FlashcardStrategyTest {

    @Mock
    private AnswerService answerService;

    @InjectMocks
    private FlashcardStrategy flashcardStrategy;

    @ParameterizedTest
    @CsvSource({
            "KNOWN,   10",
            "UNKNOWN, 0"
    })
    @DisplayName("answerScore - балл по самооценке")
    void answerScore_shouldScoreBySelfEvaluation(SelfEvaluation evaluation, int expected) {
        // given
        Answer answer = Answer.builder().selfEvaluation(evaluation).build();

        // when & then
        assertThat(flashcardStrategy.answerScore(answer)).isEqualTo(expected);
    }

    @Test
    @DisplayName("process - собирает ответ с самооценкой и сохраняет")
    void process_shouldBuildAndSaveAnswer() {
        // given
        Session session = TestData.session().build();
        FlashcardAnswerRequest request = new FlashcardAnswerRequest("q1", SelfEvaluation.KNOWN);
        when(answerService.save(any(Answer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        Answer result = flashcardStrategy.process(request, question(), session);

        // then
        assertThat(result.getOwnerId()).isEqualTo(session.getOwnerId());
        assertThat(result.getSessionId()).isEqualTo(session.getId());
        assertThat(result.getMode()).isEqualTo(LearningMode.FLASHCARD);
        assertThat(result.getQuestionId()).isEqualTo("q1");
        assertThat(result.getSelfEvaluation()).isEqualTo(SelfEvaluation.KNOWN);
    }

    @Test
    @DisplayName("averageScore - усредняет баллы ответов сессии")
    void averageScore_shouldAverageAnswerScores() {
        // given
        Answer known = Answer.builder().selfEvaluation(SelfEvaluation.KNOWN).build();
        Answer unknown = Answer.builder().selfEvaluation(SelfEvaluation.UNKNOWN).build();

        // when
        double result = flashcardStrategy.averageScore(List.of(known, unknown));

        // then
        assertThat(result).isEqualTo(5.0);
    }

    private Question question() {
        return TestData.question().build();
    }
}
