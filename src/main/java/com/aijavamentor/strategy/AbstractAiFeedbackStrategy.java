package com.aijavamentor.strategy;

import com.aijavamentor.ai_client.AiClient;
import com.aijavamentor.ai_client.AiFeedbackRequest;
import com.aijavamentor.ai_client.AiResponseParser;
import com.aijavamentor.domain.AiFeedback;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.dto.request.SubmitAnswerRequest;
import com.aijavamentor.service.AnswerService;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

/**
 * Базовая стратегия режимов с AI-оценкой ответа (QUIZ, CODE_REVIEW).
 * Инкапсулирует общий цикл: запрос фидбека у AI (синхронно или стримингом),
 * парсинг и сохранение {@link Answer}, балл из фидбека. Mode-специфика —
 * только извлечение текста ответа ({@link #userText}) и {@link #mode()}.
 * Режимы без AI-оценки (FLASHCARD) реализуют {@link LearningModeStrategy} напрямую.
 *
 * @param <T> тип запроса ответа для режима
 */
@Slf4j
public abstract class AbstractAiFeedbackStrategy<T extends SubmitAnswerRequest>
        implements LearningModeStrategy<T>, StreamingStrategy<T> {

    private final AiClient aiClient;
    private final AiResponseParser aiResponseParser;
    private final AnswerService answerService;

    protected AbstractAiFeedbackStrategy(AiClient aiClient,
                                         AiResponseParser aiResponseParser,
                                         AnswerService answerService) {
        this.aiClient = aiClient;
        this.aiResponseParser = aiResponseParser;
        this.answerService = answerService;
    }

    /**
     * Текст ответа пользователя для оценки AI — единственная mode-специфика.
     */
    protected abstract String userText(T request);

    @Override
    public Answer process(T request, Question question, Session session) {
        log.debug("Processing {} answer for session: {}, question: {}",
                mode(), session.getId(), request.questionId());
        String aiText = aiClient.generateFeedbackSync(toFeedbackRequest(request, question));
        return save(request, session, aiText);
    }

    @Override
    public Answer processStreamed(T request, Question question, Session session, String accumulatedText) {
        log.debug("Processing streamed {} answer for session: {}, question: {}",
                mode(), session.getId(), request.questionId());
        return save(request, session, accumulatedText);
    }

    @Override
    public AiFeedbackRequest toFeedbackRequest(T request, Question question) {
        return new AiFeedbackRequest(question.getContent(), userText(request), mode());
    }

    @Override
    public int answerScore(Answer answer) {
        return answer.getScore() != null ? answer.getScore() : 0;
    }

    private Answer save(T request, Session session, String aiText) {
        AiFeedback feedback = aiResponseParser.parseFeedback(aiText);
        Answer answer = Answer.builder()
                .sessionId(session.getId())
                .questionId(request.questionId())
                .userAnswer(userText(request))
                .aiFeedback(feedback)
                .score(feedback != null ? feedback.score() : 0)
                .answeredAt(LocalDateTime.now())
                .build();
        return answerService.save(answer);
    }
}
