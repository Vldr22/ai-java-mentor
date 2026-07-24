package com.aijavamentor.service;

import com.aijavamentor.BaseIntegrationTest;
import com.aijavamentor.domain.AiUsageDaily;
import com.aijavamentor.repository.AiUsageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AiUsageService IT - выборка расхода из реальной Mongo")
class AiUsageServiceIT extends BaseIntegrationTest {

    @Autowired
    private AiUsageService aiUsageService;

    @Autowired
    private AiUsageRepository aiUsageRepository;

    @BeforeEach
    void setUp() {
        aiUsageRepository.saveAll(List.of(
                usage("2026-07-10"),
                usage("2026-07-15"),
                usage("2026-07-20"),
                usage("2026-07-25")
        ));
    }

    @Test
    @DisplayName("findRange - возвращает только документы в диапазоне, отсортированные по убыванию")
    void findRange_shouldReturnDocsInRange_sortedDesc() {
        // when
        List<AiUsageDaily> result = aiUsageService.findRange(
                LocalDate.of(2026, 7, 12),
                LocalDate.of(2026, 7, 22),
                Sort.Direction.DESC);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo("2026-07-20");
        assertThat(result.get(1).getId()).isEqualTo("2026-07-15");
    }

    @Test
    @DisplayName("findRange - возвращает пусто когда в диапазоне нет документов")
    void findRange_shouldReturnEmpty_whenNoDocsInRange() {
        // when
        List<AiUsageDaily> result = aiUsageService.findRange(
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 8, 31),
                Sort.Direction.DESC);

        // then
        assertThat(result).isEmpty();
    }

    private AiUsageDaily usage(String id) {
        return AiUsageDaily.builder().id(id).costCents(BigDecimal.ZERO).build();
    }
}
