package com.aijavamentor.service;

import com.aijavamentor.constants.AiUsageKeys;
import com.aijavamentor.domain.AiUsageDaily;
import com.aijavamentor.exception.InvalidDateRangeException;
import com.aijavamentor.repository.AiUsageRepository;
import com.aijavamentor.utils.PaginationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Чтение расхода на AI за день/период (для админки).
 */
@Service
@RequiredArgsConstructor
public class AiUsageService {

    private final AiUsageRepository aiUsageRepository;
    private final MongoTemplate mongoTemplate;

    /**
     * Расход за сегодняшний день. Нулевые значения, если сегодня AI ещё не вызывался.
     */
    public AiUsageDaily findToday() {
        String todayId = AiUsageDaily.todayId();
        return aiUsageRepository.findById(todayId).orElseGet(() -> emptyUsage(todayId));
    }

    /**
     * Расход за диапазон дат (включительно), отсортированный хронологически.
     */
    public List<AiUsageDaily> findRange(LocalDate startDate, LocalDate endDate, Sort.Direction direction) {
        if (startDate.isAfter(endDate)) {
            throw InvalidDateRangeException.startAfterEnd(startDate, endDate);
        }

        Sort sort = Sort.by(PaginationUtils.resolveDirection(direction, Sort.Direction.DESC), AiUsageKeys.ID);

        Query query = new Query(
                Criteria.where(AiUsageKeys.ID)
                        .gte(startDate.format(DateTimeFormatter.ISO_LOCAL_DATE))
                        .lte(endDate.format(DateTimeFormatter.ISO_LOCAL_DATE)))
                .with(sort);

        return mongoTemplate.find(query, AiUsageDaily.class);
    }

    private AiUsageDaily emptyUsage(String id) {
        return AiUsageDaily.builder()
                .id(id)
                .costCents(BigDecimal.ZERO)
                .build();
    }
}