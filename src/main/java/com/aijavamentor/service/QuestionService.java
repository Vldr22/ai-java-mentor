package com.aijavamentor.service;

import com.aijavamentor.ai_client.AiClient;
import com.aijavamentor.domain.Question;
import com.aijavamentor.exception.ResourceNotFoundException;
import com.aijavamentor.properties.QuizProperties;
import com.aijavamentor.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Сервис для управления вопросами по темам.
 * Отвечает за получение, генерацию и сохранение вопросов.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final AiClient aiClient;
    private final QuizProperties quizProperties;

    /**
     * Возвращает вопрос по идентификатору.
     *
     * @param questionId идентификатор вопроса
     * @return вопрос
     */
    public Question getQuestionById(String questionId) {
        return questionRepository.findById(questionId)
                .orElseThrow(() -> ResourceNotFoundException.questionById(questionId));
    }

    /**
     * Возвращает следующий вопрос по теме.
     * Если вопросов меньше порога — генерирует батч через AI.
     * Выбирает вопрос с наименьшим количеством показов.
     *
     * @param topicName название темы
     * @return вопрос по теме
     */
    public Question getNextQuestion(String topicName) {
        List<Question> questions = questionRepository.findByTopicName(topicName);

        if (questions.size() < quizProperties.refillThreshold()) {
            log.debug("Questions below threshold for topic: {}, generating batch via AI", topicName);
            generateAndSaveBatch(topicName, quizProperties.batchSize());
            questions = questionRepository.findByTopicName(topicName);
        }

        return questions.stream()
                .min(Comparator.comparingInt(Question::getUsedCount))
                .orElseThrow(() -> ResourceNotFoundException.questionById(topicName));
    }

    /**
     * Генерирует батч вопросов через AI за один запрос и сохраняет в БД.
     * Размер батча ограничен maxBatchSize из конфигурации.
     *
     * @param topicName     название темы
     * @param requestedSize желаемый размер батча
     */
    private void generateAndSaveBatch(String topicName, int requestedSize) {
        int size = Math.min(requestedSize, quizProperties.maxBatchSize());
        log.debug("Generating batch of {} questions for topic: {}", size, topicName);

        List<String> contents = aiClient.generateQuestions(topicName, size);

        List<Question> batch = contents.stream()
                .map(content -> Question.builder()
                        .topicName(topicName)
                        .content(content)
                        .usedCount(0)
                        .createdAt(LocalDateTime.now())
                        .build())
                .toList();

        questionRepository.saveAll(batch);
    }
}