package com.aijavamentor.strategy;

import com.aijavamentor.client.AiFeedbackRequest;
import com.aijavamentor.client.tool.FeedbackParser;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.dto.request.CodeReviewAnswerRequest;
import com.aijavamentor.service.AnswerService;
import com.aijavamentor.support.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
@DisplayName("CodeReviewStrategy - режим CODE_REVIEW")
class CodeReviewStrategyTest {

    @Mock
    private FeedbackParser feedbackParser;

    @Mock
    private AnswerService answerService;

    @InjectMocks
    private CodeReviewStrategy codeReviewStrategy;

    @Test
    @DisplayName("toFeedbackRequest - использует тип контента CODE_REVIEW")
    void toFeedbackRequest_shouldUseCodeReviewContentType() {
        // given
        Question question = TestData.question().content("плохой код").build();
        CodeReviewAnswerRequest request = new CodeReviewAnswerRequest("q1", "ревью кода");

        // when
        AiFeedbackRequest result = codeReviewStrategy.toFeedbackRequest(request, question);

        // then
        assertThat(result.contentType()).isEqualTo(ContentType.CODE_REVIEW);
    }
}
