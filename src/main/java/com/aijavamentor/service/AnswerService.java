package com.aijavamentor.service;

import com.aijavamentor.ai_client.AiClient;
import com.aijavamentor.ai_client.AiResponseParser;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.enums.SelfEvaluation;
import com.aijavamentor.dto.response.AiFeedbackResponse;
import com.aijavamentor.repository.AnswerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис для управления ответами пользователя.
 * Отвечает за сохранение ответов и получение AI фидбека.
 * Парсинг AI ответа выполняется один раз при сохранении.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnswerService {

    private final AnswerRepository answerRepository;
    private final AiClient aiClient;
    private final ObjectMapper objectMapper;

    /**
     * Получает оценку от AI и сохраняет ответ в режиме QUIZ.
     *
     * @param sessionId  идентификатор сессии
     * @param questionId идентификатор вопроса
     * @param userAnswer текст ответа пользователя
     * @param question   текст вопроса для AI
     * @return сохранённый ответ
     */
    public Answer saveQuizAnswer(String sessionId, String questionId,
                                 String userAnswer, String question) {
        log.debug("Saving quiz answer for session: {}, question: {}", sessionId, questionId);

        String aiResponse = aiClient.evaluateAnswer(question, userAnswer);
        AiFeedbackResponse feedback = parseAiFeedback(aiResponse);

        Answer answer = buildQuizAnswer(sessionId, questionId, userAnswer, aiResponse, feedback);
        return answerRepository.save(answer);
    }

    /**
     * Сохраняет самооценку пользователя в режиме FLASHCARD.
     *
     * @param sessionId      идентификатор сессии
     * @param questionId     идентификатор вопроса
     * @param selfEvaluation оценка пользователя
     * @return сохранённый ответ
     */
    public Answer saveFlashcardAnswer(String sessionId, String questionId,
                                      SelfEvaluation selfEvaluation) {
        log.debug("Saving flashcard answer for session: {}, question: {}", sessionId, questionId);
        Answer answer = buildFlashcardAnswer(sessionId, questionId, selfEvaluation);
        return answerRepository.save(answer);
    }

    /**
     * Возвращает все ответы по сессии.
     *
     * @param sessionId идентификатор сессии
     * @return список ответов
     */
    public List<Answer> getAnswersBySessionId(String sessionId) {
        return answerRepository.findBySessionId(sessionId);
    }

    /**
     * Парсит JSON ответ AI в объект {@link AiFeedbackResponse}.
     * @param aiResponse сырой JSON ответ от AI
     * @return распарсенный фидбек или null при ошибке
     */
    public AiFeedbackResponse parseAiFeedback(String aiResponse) {
        try {
            String cleaned = AiResponseParser.cleanMarkdown(aiResponse);
            return objectMapper.readValue(cleaned, AiFeedbackResponse.class);
        } catch (Exception e) {
            log.warn("Failed to parse AI response: {}", aiResponse);
            return null;
        }
    }

    private Answer buildQuizAnswer(String sessionId, String questionId,
                                   String userAnswer, String aiResponse,
                                   AiFeedbackResponse feedback) {
        return Answer.builder()
                .sessionId(sessionId)
                .questionId(questionId)
                .userAnswer(userAnswer)
                .aiFeedback(aiResponse)
                .score(feedback != null ? feedback.score() : 0)
                .answeredAt(LocalDateTime.now())
                .build();
    }

    private Answer buildFlashcardAnswer(String sessionId, String questionId,
                                        SelfEvaluation selfEvaluation) {
        return Answer.builder()
                .sessionId(sessionId)
                .questionId(questionId)
                .selfEvaluation(selfEvaluation)
                .answeredAt(LocalDateTime.now())
                .build();
    }

}