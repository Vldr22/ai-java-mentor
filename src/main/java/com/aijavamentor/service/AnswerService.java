package com.aijavamentor.service;

import com.aijavamentor.domain.Answer;
import com.aijavamentor.repository.AnswerRepository;
import com.aijavamentor.strategy.LearningModeStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Хранение и чтение ответов. Построение {@link Answer} — на стратегиях режима
 * ({@link LearningModeStrategy}), здесь только save/read.
 */
@Service
@RequiredArgsConstructor
public class AnswerService {

    private final AnswerRepository answerRepository;

    public Answer save(Answer answer) {
        return answerRepository.save(answer);
    }

    public List<Answer> getAnswersBySessionId(String sessionId) {
        return answerRepository.findBySessionId(sessionId);
    }
}
