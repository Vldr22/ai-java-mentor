package com.aijavamentor.strategy;

import com.aijavamentor.domain.Answer;
import com.aijavamentor.domain.Question;
import com.aijavamentor.domain.Session;
import com.aijavamentor.domain.enums.LearningMode;
import com.aijavamentor.dto.request.SubmitAnswerRequest;

import java.util.List;

/**
 * Стратегия режима обучения. Инкапсулирует всю логику, зависящую от {@link LearningMode}:
 * обработку ответа, подсчёт балла и поддержку стриминга.
 * Дженерик {@code T} фиксирует конкретный тип запроса режима — реализация работает
 * со своим запросом без приведения типов и null-проверок.
 * Новый режим = новая реализация, существующий код не меняется.
 *
 * @param <T> тип запроса ответа для этого режима
 */
public interface LearningModeStrategy<T extends SubmitAnswerRequest> {

    LearningMode mode();

    /**
     * Обрабатывает ответ пользователя и сохраняет результат.
     */
    Answer process(T request, Question question, Session session);

    /**
     * Балл за один ответ.
     * В QUIZ — от AI,
     * в FLASHCARD — от самооценки.
     */
    int answerScore(Answer answer);

    /**
     * Средний балл по ответам сессии. Логика едина для всех режимов.
     */
    default double averageScore(List<Answer> answers) {
        return answers.stream().mapToInt(this::answerScore).average().orElse(0.0);
    }
}
