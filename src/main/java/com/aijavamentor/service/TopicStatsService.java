package com.aijavamentor.service;

import com.aijavamentor.domain.TopicStats;
import com.aijavamentor.domain.enums.TopicName;
import com.aijavamentor.repository.TopicStatsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Сервис для управления статистикой по темам.
 * Обновляется при завершении каждой сессии.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TopicStatsService {

    private final TopicStatsRepository topicStatsRepository;

    public List<TopicStats> getAllStats() {
        return topicStatsRepository.findAll();
    }

    /**
     * Обновляет статистику по теме после завершения сессии.
     * Создаёт запись если её ещё нет.
     *
     * @param topicName             тема
     * @param sessionTotalQuestions количество вопросов в сессии
     * @param averageScore          средний балл завершённой сессии
     */
    @Transactional
    public void updateStats(TopicName topicName, int sessionTotalQuestions, double averageScore) {
        log.debug("Updating topic stats for: {}", topicName);
        TopicStats stats = topicStatsRepository.findByTopicName(topicName.name())
                .orElseGet(() -> buildNewStats(topicName));

        stats.setTotalSessions(stats.getTotalSessions() + 1);
        stats.setTotalQuestions(stats.getTotalQuestions() + sessionTotalQuestions);
        stats.setTotalScore(stats.getTotalScore() + averageScore);
        stats.setAverageScore(calculateAverage(stats.getTotalScore(), stats.getTotalSessions()));
        stats.setLastPracticedAt(LocalDateTime.now());
        topicStatsRepository.save(stats);
    }

    /**
     * Возвращает статистику по теме.
     *
     * @param topicName название темы
     * @return статистика или empty если нет данных
     */
    public Optional<TopicStats> getStats(String topicName) {
        return topicStatsRepository.findByTopicName(topicName);
    }

    private double calculateAverage(double totalScore, int totalSessions) {
        return Math.round(totalScore / totalSessions * 100.0) / 100.0;
    }

    private TopicStats buildNewStats(TopicName topicName) {
        return TopicStats.builder()
                .topicName(topicName.name())
                .totalSessions(0)
                .totalQuestions(0)
                .build();
    }
}