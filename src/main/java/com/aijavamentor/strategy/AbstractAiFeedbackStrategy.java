package com.aijavamentor.strategy;

import com.aijavamentor.client.AiFeedbackRequest;
import com.aijavamentor.client.tool.FeedbackParser;
import com.aijavamentor.domain.AiFeedback;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.dto.request.SubmitAnswerRequest;
import com.aijavamentor.exception.InvalidLearningRequestException;

import java.time.LocalDateTime;

/**
 * Базовая стратегия режимов с AI-оценкой ответа.
 * Формирует ответ по накопленной оценке AI. Режим определяет текст ответа и тип контента.
 * Обычный путь не поддерживается ({@link #process} отклоняет его).
 *
 * @param <T> тип запроса ответа для режима
 */
public abstract class AbstractAiFeedbackStrategy<T extends SubmitAnswerRequest>
        implements LearningModeStrategy<T>, StreamingStrategy<T> {

    private final FeedbackParser feedbackParser;

    protected AbstractAiFeedbackStrategy(FeedbackParser feedbackParser) {
        this.feedbackParser = feedbackParser;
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
        return buildAnswer(request, session, accumulatedText);
    }

    @Override
    public AiFeedbackRequest toFeedbackRequest(T request, Question question) {
        return new AiFeedbackRequest(question.getContent(), userText(request), mode().getContentType());
    }

    @Override
    public int answerScore(Answer answer) {
        return answer.getScore() != null ? answer.getScore() : 0;
    }

    private Answer buildAnswer(T request, Session session, String aiText) {
        AiFeedback feedback = feedbackParser.parseFeedback(aiText);
        return Answer.builder()
                .ownerId(session.getOwnerId())
                .sessionId(session.getId())
                .mode(mode())
                .questionId(request.questionId())
                .userAnswer(userText(request))
                .aiFeedback(feedback)
                .score(feedback.score())
                .answeredAt(LocalDateTime.now())
                .build();
    }
}
