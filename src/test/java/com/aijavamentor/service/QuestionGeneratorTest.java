package com.aijavamentor.service;

import com.aijavamentor.client.AiClient;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.enums.ContentType;
import com.aijavamentor.domain.enums.TopicName;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("QuestionGenerator - генерация вопросов через AI")
class QuestionGeneratorTest {

    private static final TopicName TOPIC = TopicName.OOP;
    private static final ContentType CONTENT = ContentType.THEORY;

    @Mock
    private AiClient aiClient;

    @InjectMocks
    private QuestionGenerator questionGenerator;

    @Test
    @DisplayName("generate - собирает Question из текстов, полученных от AI")
    void generate_shouldBuildQuestionsFromAiContents() {
        // given
        List<String> contents = List.of("Что такое инкапсуляция?", "Что такое полиморфизм?");
        when(aiClient.generateQuestions(TOPIC.name(), CONTENT, 2)).thenReturn(contents);

        // when
        List<Question> result = questionGenerator.generate(TOPIC, CONTENT, 2);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getContent()).isEqualTo("Что такое инкапсуляция?");
        assertThat(result.get(1).getContent()).isEqualTo("Что такое полиморфизм?");

        assertThat(result).allSatisfy(question -> {
            assertThat(question.getTopicName()).isEqualTo(TOPIC);
            assertThat(question.getContentType()).isEqualTo(CONTENT);
            assertThat(question.getUsedCount()).isZero();
        });
    }
}
