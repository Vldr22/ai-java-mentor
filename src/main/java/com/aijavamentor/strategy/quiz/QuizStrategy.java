package com.aijavamentor.strategy.quiz;

import com.aijavamentor.ai_client.AiClient;
import com.aijavamentor.ai_client.AiFeedbackRequest;
import com.aijavamentor.ai_client.AiResponseParser;
import com.aijavamentor.domain.AiFeedback;
import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.dto.request.QuizAnswerRequest;
import com.aijavamentor.service.AnswerService;
import com.aijavamentor.strategy.LearningModeStrategy;
import com.aijavamentor.strategy.StreamingStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Стратегия режима QUIZ. Ответ оценивает AI (синхронно или стримингом),
 * балл берётся из фидбека AI.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class QuizStrategy implements LearningModeStrategy<QuizAnswerRequest>, StreamingStrategy<QuizAnswerRequest> {

    private final AiClient aiClient;
    private final AiResponseParser aiResponseParser;
    private final AnswerService answerService;

    @Override
    public LearningMode mode() {
        return LearningMode.QUIZ;
    }

    @Override
    public Answer process(QuizAnswerRequest request, Question question, Session session) {
        log.debug("Processing QUIZ answer for session: {}, question: {}",
                session.getId(), request.questionId());
        String aiResponse = aiClient.generateFeedbackSync(toFeedbackRequest(request, question));
        return save(request, session, aiResponse);
    }

    @Override
    public AiFeedbackRequest toFeedbackRequest(QuizAnswerRequest request, Question question) {
        return new AiFeedbackRequest(question.getContent(), request.userAnswer(), LearningMode.QUIZ);
    }

    @Override
    public Answer processStreamed(QuizAnswerRequest request, Question question, Session session, String accumulatedText) {
        log.debug("Processing streamed QUIZ answer for session: {}, question: {}",
                session.getId(), request.questionId());
        return save(request, session, accumulatedText);
    }

    @Override
    public int answerScore(Answer answer) {
        return answer.getScore() != null ? answer.getScore() : 0;
    }

    private Answer save(QuizAnswerRequest request, Session session, String aiText) {
        AiFeedback feedback = aiResponseParser.parseFeedback(aiText);
        Answer answer = Answer.builder()
                .sessionId(session.getId())
                .questionId(request.questionId())
                .userAnswer(request.userAnswer())
                .aiFeedback(feedback)
                .score(feedback != null ? feedback.score() : 0)
                .answeredAt(LocalDateTime.now())
                .build();
        return answerService.save(answer);
    }
}
