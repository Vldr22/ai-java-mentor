package com.aijavamentor.service;

import com.aijavamentor.domain.Answer;
import com.aijavamentor.repository.AnswerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Сервис для управления ответами пользователя.
 * Не содержит mode-специфичной логики — построение {@link Answer} выполняют
 * реализации {@code LearningModeStrategy}, этот сервис только сохраняет и читает.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnswerService {

    private final AnswerRepository answerRepository;

    public Answer save(Answer answer) {
        log.debug("Saving answer for session: {}, question: {}", answer.getSessionId(), answer.getQuestionId());
        return answerRepository.save(answer);
    }

    public List<Answer> getAnswersBySessionId(String sessionId) {
        return answerRepository.findBySessionId(sessionId);
    }
}
