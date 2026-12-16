package com.aijavamentor.service;

import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.dto.internal.QuestionStatsUpdate;
import com.aijavamentor.dto.internal.RecordedAnswer;
import com.aijavamentor.repository.AnswerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сохранение ответов и связанного с ними прогресса сессии.
 */
@Service
@RequiredArgsConstructor
public class AnswerService {

    private final AnswerRepository answerRepository;
    private final SessionService sessionService;
    private final QuestionService questionService;

    /**
     * Фиксирует ответ, прогресс и статистику вопроса одной транзакцией MongoDB.
     */
    @Transactional
    public RecordedAnswer recordAnswer(Session processing, Answer answer) {
        Session updated = sessionService.completeAnswer(processing);
        Answer saved = answerRepository.insert(answer);

        if (updated.getMode() != LearningMode.FLASHCARD) {
            questionService.updateQuestionStats(new QuestionStatsUpdate(saved.getQuestionId(), updated.getTopicName().name(), updated.getMode().getContentType(), saved.getScore() != null ? saved.getScore() : 0, saved.getUserAnswer()));
        }

        return new RecordedAnswer(saved, sessionService.isSessionCompleted(updated));
    }

    /**
     * Возвращает ответы для расчёта результата сессии.
     */
    public List<Answer> getAnswersBySessionId(String sessionId) {
        return answerRepository.findBySessionId(sessionId);
    }
}
