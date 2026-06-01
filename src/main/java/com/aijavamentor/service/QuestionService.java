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
import java.util.List;

/**
 * Сервис для управления вопросами по темам.
 * Отвечает за получение, генерацию и сохранение вопросов.
 * Использует Redis кэш для хранения ID вопросов по темам.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final AiClient aiClient;
    private final QuizProperties quizProperties;
    private final QuestionCacheService cacheService;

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
     * Проверяет порог вопросов, берёт из кэша и инкрементирует счётчики.
     *
     * @param topicName название темы
     * @return вопрос по теме
     */
    public Question getNextQuestion(String topicName) {
        ensureSufficientQuestions(topicName);
        String questionId = resolveNextQuestionId(topicName);
        return loadAndTrackQuestion(topicName, questionId);
    }

    /**
     * Обновляет лучший результат для вопроса если текущий score выше.
     *
     * @param questionId идентификатор вопроса
     * @param score      текущий балл
     * @param userAnswer текст ответа пользователя
     */
    public void updateBestScore(String questionId, int score, String userAnswer) {
        Question question = getQuestionById(questionId);
        if (score > question.getBestScore()) {
            question.setBestScore(score);
            question.setBestAnswer(userAnswer);
            questionRepository.save(question);
            log.debug("Updated best score for question: {}, score: {}", questionId, score);
        }
    }

    /**
     * Проверяет количество вопросов по теме и генерирует батч если ниже порога.
     *
     * @param topicName название темы
     */
    private void ensureSufficientQuestions(String topicName) {
        List<Question> questions = questionRepository.findByTopicName(topicName);
        if (questions.size() < quizProperties.refillThreshold()) {
            log.debug("Questions below threshold for topic: {}, generating batch via AI", topicName);
            generateAndSaveBatch(topicName, quizProperties.batchSize());
            questions = questionRepository.findByTopicName(topicName);
            cacheService.evict(topicName);
            cacheQuestions(topicName, questions);
        }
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

    /**
     * Возвращает ID следующего вопроса из кэша.
     * При cache miss загружает вопросы из MongoDB и кэширует.
     *
     * @param topicName название темы
     * @return ID вопроса
     */
    private String resolveNextQuestionId(String topicName) {
        String questionId = cacheService.getNextQuestionId(topicName);
        if (questionId == null) {
            List<Question> questions = questionRepository.findByTopicName(topicName);
            cacheQuestions(topicName, questions);
            questionId = cacheService.getNextQuestionId(topicName);
        }
        return questionId;
    }

    /**
     * Загружает вопрос из MongoDB и инкрементирует счётчики использования.
     *
     * @param topicName  название темы
     * @param questionId идентификатор вопроса
     * @return вопрос
     */
    private Question loadAndTrackQuestion(String topicName, String questionId) {
        Question question = getQuestionById(questionId);
        incrementUsedCount(question);
        cacheService.incrementScore(topicName, questionId);
        return question;
    }

    /**
     * Кэширует вопросы в Redis ScoredSortedSet с usedCount как score.
     *
     * @param topicName название темы
     * @param questions список вопросов для кэширования
     */
    private void cacheQuestions(String topicName, List<Question> questions) {
        List<QuestionCacheService.QuestionScore> scores = questions.stream()
                .map(q -> new QuestionCacheService.QuestionScore(q.getId(), q.getUsedCount()))
                .toList();
        cacheService.addQuestions(topicName, scores);
    }

    /**
     * Инкрементирует счётчик использования вопроса.
     *
     * @param question вопрос
     */
    private void incrementUsedCount(Question question) {
        question.setUsedCount(question.getUsedCount() + 1);
        question.setLastUsedAt(LocalDateTime.now());
        questionRepository.save(question);
        log.debug("Incremented usedCount for question: {}", question.getId());
    }
}