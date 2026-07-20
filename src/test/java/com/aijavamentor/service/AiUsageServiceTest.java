package com.aijavamentor.service;

import com.aijavamentor.domain.AiUsageDaily;
import com.aijavamentor.exception.InvalidDateRangeException;
import com.aijavamentor.repository.AiUsageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AiUsageService - чтение расхода на AI")
class AiUsageServiceTest {

    @Mock
    private AiUsageRepository aiUsageRepository;

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private AiUsageService aiUsageService;

    private String todayId;

    @BeforeEach
    void setUp() {
        todayId = AiUsageDaily.todayId();
    }

    @Test
    @DisplayName("findToday - возвращает сохранённый расход когда документ дня есть")
    void findToday_shouldReturnStoredUsage_whenExists() {
        // given
        AiUsageDaily usage = buildUsageDaily(todayId, new BigDecimal("10"));
        when(aiUsageRepository.findById(todayId)).thenReturn(Optional.of(usage));

        //when
        AiUsageDaily result = aiUsageService.findToday();

        //then
        assertThat(result).isEqualTo(usage);
    }

    @Test
    @DisplayName("findToday - возвращает нулевой расход когда за сегодня вызовов ещё не было")
    void findToday_shouldReturnZeroUsage_whenAbsent() {
        // given
        when(aiUsageRepository.findById(todayId)).thenReturn(Optional.empty());

        //when
        AiUsageDaily result = aiUsageService.findToday();

        //then
        assertThat(result.getId()).isEqualTo(todayId);
        assertThat(result.getCostCents()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("findRange - бросает исключение когда начало диапазона позже конца")
    void findRange_shouldThrow_whenStartAfterEnd() {
        // given
        LocalDate startDate = LocalDate.of(2026, 7, 20);
        LocalDate endDate = LocalDate.of(2026, 7, 10);

        // when & then
        assertThatThrownBy(() -> aiUsageService.findRange(startDate, endDate, Sort.Direction.DESC))
                .isInstanceOf(InvalidDateRangeException.class);
        verifyNoInteractions(mongoTemplate);
    }

    private AiUsageDaily buildUsageDaily(String todayId, BigDecimal amount) {
        return AiUsageDaily.builder()
                .id(todayId)
                .costCents(amount)
                .build();
    }
}
