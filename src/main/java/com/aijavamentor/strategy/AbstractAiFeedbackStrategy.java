package com.aijavamentor.strategy;

import com.aijavamentor.client.AiFeedbackRequest;
import com.aijavamentor.client.tool.FeedbackParser;
import com.aijavamentor.domain.AiFeedback;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.dto.request.SubmitAnswerRequest;
import com.aijavamentor.exception.InvalidLearningRequestException;
import com.aijavamentor.service.AnswerService;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

/**
 * Базовая стратегия режимов с AI-оценкой ответа.
 * Оценка идёт только стримингом: общий цикл — парсинг накопленного фидбека
 * и сохранение {@link Answer}, балл из фидбека. Mode-специфика —
 * только извлечение текста ответа ({@link #userText}) и {@link #mode()}.
 * Обычный путь не поддерживается ({@link #process} отклоняет его).
 *
 * @param <T> тип запроса ответа для режима
 */
@Slf4j
public abstract class AbstractAiFeedbackStrategy<T extends SubmitAnswerRequest>
        implements LearningModeStrategy<T>, StreamingStrategy<T> {

    private final FeedbackParser feedbackParser;
    private final AnswerService answerService;

    protected AbstractAiFeedbackStrategy(FeedbackParser feedbackParser,
                                         AnswerService answerService) {
        this.feedbackParser = feedbackParser;
        this.answerService = answerService;
    }

    /**
     * Текст ответа пользователя для оценки AI — единственная mode-специфика.
     */
    protected abstract String userText(T request);

    @Override
    public Answer process(T request, Question question, Session session) {
        throw InvalidLearningRequestException.syncNotSupported(mode());
    }

    @Override
    public Answer processStreamed(T request, Question question, Session session, String accumulatedText) {
        return save(request, session, accumulatedText);
    }

    @Override
    public AiFeedbackRequest toFeedbackRequest(T request, Question question) {
        return new AiFeedbackRequest(question.getContent(), userText(request), mode().getContentType());
    }

    @Override
    public int answerScore(Answer answer) {
        return answer.getScore() != null ? answer.getScore() : 0;
    }

    private Answer save(T request, Session session, String aiText) {
        AiFeedback feedback = feedbackParser.parseFeedback(aiText);
        Answer answer = Answer.builder()
                .ownerId(session.getOwnerId())
                .sessionId(session.getId())
                .mode(mode())
                .questionId(request.questionId())
                .userAnswer(userText(request))
                .aiFeedback(feedback)
                .score(feedback.score())
                .answeredAt(LocalDateTime.now())
                .build();
        return answerService.save(answer);
    }
}
