package com.aijavamentor.service;

import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.exception.InsufficientQuestionsException;
import com.aijavamentor.exception.InvalidSessionStateException;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.repository.QuestionRepository;
import com.aijavamentor.service.cache.QuestionCacheService;
import com.aijavamentor.service.cache.QuestionRankingService;
import com.aijavamentor.support.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("QuestionService - выдача вопросов в сессию")
class QuestionServiceTest {

    private static final TopicName TOPIC = TopicName.OOP;
    private static final ContentType CONTENT = ContentType.THEORY;
    private static final String QUESTION_ID = "q1";

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private QuestionRankingService rankingService;

    @Mock
    private QuestionCacheService questionCacheService;

    @Mock
    private QuestionPoolService questionPoolService;

    @InjectMocks
    private QuestionService questionService;

    @Test
    @DisplayName("getQuestionById - берёт вопрос из кэша когда он там есть")
    void getQuestionById_shouldReturnFromCache_whenCached() {
        // given
        Question question = TestData.question().id(QUESTION_ID).build();
        when(questionCacheService.get(QUESTION_ID)).thenReturn(Optional.of(question));

        // when
        Question result = questionService.getQuestionById(QUESTION_ID);

        // then
        assertThat(result).isEqualTo(question);
    }

    @Test
    @DisplayName("getQuestionById - идёт в Mongo при промахе кэша")
    void getQuestionById_shouldReturnFromRepo_whenCacheMiss() {
        // given
        Question question = TestData.question().id(QUESTION_ID).build();
        when(questionCacheService.get(QUESTION_ID)).thenReturn(Optional.empty());
        when(questionRepository.findById(QUESTION_ID)).thenReturn(Optional.of(question));

        // when
        Question result = questionService.getQuestionById(QUESTION_ID);

        // then
        assertThat(result).isEqualTo(question);
    }

    @Test
    @DisplayName("getQuestionById - бросает NotFound когда вопроса нет ни в кэше, ни в Mongo")
    void getQuestionById_shouldThrow_whenNotFoundAnywhere() {
        // given
        when(questionCacheService.get(QUESTION_ID)).thenReturn(Optional.empty());
        when(questionRepository.findById(QUESTION_ID)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> questionService.getQuestionById(QUESTION_ID))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("prepareSessionQuestions - возвращает id вопросов когда их достаточно")
    void prepareSessionQuestions_shouldReturnIds_whenEnough() {
        // given
        int count = 2;
        List<String> ids = List.of("q0", "q1");
        when(rankingService.getQuestionIdsForSession(TOPIC.name(), CONTENT, count)).thenReturn(ids);
        when(questionRepository.findAllById(ids))
                .thenReturn(List.of(TestData.question().id("q0").build(), TestData.question().id("q1").build()));

        // when
        List<String> result = questionService.prepareSessionQuestions(TOPIC, CONTENT, count);

        // then
        assertThat(result).isEqualTo(ids);
        verify(questionPoolService).ensureAvailable(TOPIC, CONTENT, count);
    }

    @Test
    @DisplayName("prepareSessionQuestions - бросает Insufficient когда вопросов меньше нужного")
    void prepareSessionQuestions_shouldThrow_whenInsufficient() {
        // given
        int count = 2;
        when(rankingService.getQuestionIdsForSession(TOPIC.name(), CONTENT, count)).thenReturn(List.of("q0"));

        // when & then
        assertThatThrownBy(() -> questionService.prepareSessionQuestions(TOPIC, CONTENT, count))
                .isInstanceOf(InsufficientQuestionsException.class);
    }

    @Test
    @DisplayName("getQuestionForSession - бросает InvalidState когда сессия не подготовлена")
    void getQuestionForSession_shouldThrow_whenNotPrepared() {
        // given
        Session session = TestData.session().build();

        // when & then
        assertThatThrownBy(() -> questionService.getQuestionForSession(session))
                .isInstanceOf(InvalidSessionStateException.class);
    }

    @Test
    @DisplayName("getQuestionForSession - бросает InvalidState когда вопросы исчерпаны")
    void getQuestionForSession_shouldThrow_whenExhausted() {
        // given
        Session session = TestData.session()
                .questionIds(List.of("q0"))
                .totalQuestions(1)
                .build();

        // when & then
        assertThatThrownBy(() -> questionService.getQuestionForSession(session))
                .isInstanceOf(InvalidSessionStateException.class);
    }

    @Test
    @DisplayName("getQuestionForSession - отдаёт следующий вопрос по числу отвеченных")
    void getQuestionForSession_shouldReturnNextQuestion_whenReady() {
        // given
        Session session = TestData.session()
                .questionIds(List.of("q0", "q1"))
                .totalQuestions(0)
                .build();
        Question question = TestData.question().id("q0").build();
        when(questionCacheService.get("q0")).thenReturn(Optional.of(question));

        // when
        Question result = questionService.getQuestionForSession(session);

        // then
        assertThat(result).isEqualTo(question);
    }
}