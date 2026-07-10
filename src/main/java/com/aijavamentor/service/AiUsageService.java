package com.aijavamentor.service;

import com.aijavamentor.constants.AiUsageKeys;
import com.aijavamentor.domain.AiUsageDaily;
import com.aijavamentor.repository.AiUsageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Чтение расхода на AI за день/период (для админки).
 */
@Service
@RequiredArgsConstructor
public class AiUsageService {

    private final AiUsageRepository aiUsageRepository;

    /**
     * Расход за сегодняшний день. Пусто, если сегодня AI ещё не вызывался.
     */
    public Optional<AiUsageDaily> findToday() {
        return aiUsageRepository.findById(AiUsageDaily.todayId());
    }

    /**
     * Расход за диапазон дат (включительно), отсортированный хронологически.
     */
    public List<AiUsageDaily> findRange(LocalDate startDate, LocalDate endDate, Sort.Direction direction) {
        Sort.Direction effectiveDirection = Objects.requireNonNullElse(direction, Sort.Direction.DESC);
        Sort sort = Sort.by(effectiveDirection, AiUsageKeys.ID);

        return aiUsageRepository.findByIdBetween(
                startDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
                endDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
                sort);
    }
}
