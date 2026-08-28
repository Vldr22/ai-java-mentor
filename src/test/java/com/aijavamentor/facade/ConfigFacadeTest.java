package com.aijavamentor.facade;

import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.domain.enums.SessionLength;
import com.aijavamentor.dto.response.ClientConfigResponse;
import com.aijavamentor.dto.response.DemoLimitsResponse;
import com.aijavamentor.dto.response.SessionLimitResponse;
import com.aijavamentor.properties.DemoLimitProperties;
import com.aijavamentor.properties.SessionLengthProperties;
import com.aijavamentor.properties.ValidationProperties;
import com.aijavamentor.service.DemoLimitService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ConfigFacade - клиентская конфигурация")
class ConfigFacadeTest {

    private static final int MAX_ANSWER_LENGTH = 2000;
    private static final int ANY_MAX_QUESTIONS = 7;
    private static final int THEORY_SHORT = 5;
    private static final int CODE_REVIEW_LONG = 6;
    private static final int DEMO_SESSIONS = 2;
    private static final int DEMO_QUIZ_QUESTIONS = 10;

    @Mock
    private ValidationProperties validationProperties;

    @Mock
    private SessionLengthProperties sessionLengthProperties;

    @Mock
    private DemoLimitProperties demoLimitProperties;

    @InjectMocks
    private ConfigFacade configFacade;

    @Test
    @DisplayName("getClientConfig - отдаёт максимальную длину ответа из настроек")
    void getClientConfig_shouldReturnMaxAnswerLength() {
        // given
        when(validationProperties.maxAnswerLength()).thenReturn(MAX_ANSWER_LENGTH);

        // when
        ClientConfigResponse result = configFacade.getClientConfig();

        // then
        assertThat(result.maxAnswerLength()).isEqualTo(MAX_ANSWER_LENGTH);
    }

    @Test
    @DisplayName("getClientConfig - отдаёт лимит для каждого сочетания длины сессии и типа контента")
    void getClientConfig_shouldReturnLimitForEveryCombination() {
        // given
        when(sessionLengthProperties.maxQuestions(any(), any())).thenReturn(ANY_MAX_QUESTIONS);

        // when
        List<SessionLimitResponse> limits = configFacade.getClientConfig().sessionLimits();

        // then
        assertThat(limits).hasSize(SessionLength.values().length * ContentType.values().length);
        assertThat(limits).extracting(SessionLimitResponse::length)
                .contains(SessionLength.values());
        assertThat(limits).extracting(SessionLimitResponse::contentType)
                .contains(ContentType.values());
        assertThat(limits).doesNotHaveDuplicates();
    }

    @Test
    @DisplayName("getClientConfig - отдаёт ограничения демо-доступа из настроек")
    void getClientConfig_shouldReturnDemoLimits() {
        // given
        when(demoLimitProperties.maxSessionsPerMode()).thenReturn(DEMO_SESSIONS);
        when(demoLimitProperties.maxQuestions()).thenReturn(Map.of(LearningMode.QUIZ, DEMO_QUIZ_QUESTIONS));

        // when
        DemoLimitsResponse demoLimits = configFacade.getClientConfig().demoLimits();

        // then
        assertThat(demoLimits.sessionLength()).isEqualTo(DemoLimitService.ALLOWED_SESSION_LENGTH);
        assertThat(demoLimits.maxSessionsPerMode()).isEqualTo(DEMO_SESSIONS);
        assertThat(demoLimits.maxQuestions()).containsEntry(LearningMode.QUIZ, DEMO_QUIZ_QUESTIONS);
    }

    @Test
    @DisplayName("getClientConfig - берёт количество вопросов из настроек по длине сессии и типу контента")
    void getClientConfig_shouldTakeMaxQuestionsFromProperties() {
        // given
        when(sessionLengthProperties.maxQuestions(any(), any())).thenReturn(ANY_MAX_QUESTIONS);
        when(sessionLengthProperties.maxQuestions(SessionLength.SHORT, ContentType.THEORY))
                .thenReturn(THEORY_SHORT);
        when(sessionLengthProperties.maxQuestions(SessionLength.LONG, ContentType.CODE_REVIEW))
                .thenReturn(CODE_REVIEW_LONG);

        // when
        List<SessionLimitResponse> limits = configFacade.getClientConfig().sessionLimits();

        // then
        assertThat(limits).contains(
                new SessionLimitResponse(SessionLength.SHORT, ContentType.THEORY, THEORY_SHORT),
                new SessionLimitResponse(SessionLength.LONG, ContentType.CODE_REVIEW, CODE_REVIEW_LONG));
    }
}
