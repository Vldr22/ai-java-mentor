package com.aijavamentor.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PaginationUtils - резолв пагинации и сортировки")
class PaginationUtilsTest {

    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 100;
    private static final Sort SORT = Sort.unsorted();

    @Test
    @DisplayName("toPageable - подставляет дефолты когда page и size null")
    void toPageable_shouldUseDefaults_whenPageAndSizeNull() {
        // when
        Pageable result = PaginationUtils.toPageable(null, null, DEFAULT_SIZE, MAX_SIZE, SORT);

        // then
        assertThat(result.getPageNumber()).isZero();
        assertThat(result.getPageSize()).isEqualTo(DEFAULT_SIZE);
    }

    @ParameterizedTest
    @CsvSource({
            "-5, 0",
            "2,  2"
    })
    @DisplayName("toPageable - номер страницы")
    void toPageable_shouldResolvePageNumber(int requestedPage, int expectedPage) {
        // when
        Pageable result = PaginationUtils.toPageable(requestedPage, 10, DEFAULT_SIZE, MAX_SIZE, SORT);

        // then
        assertThat(result.getPageNumber()).isEqualTo(expectedPage);
    }

    @ParameterizedTest
    @CsvSource({
            "0,    1",
            "1000, 100",
            "30,   30"
    })
    @DisplayName("toPageable - клэмп размера страницы")
    void toPageable_shouldClampSize(int requestedSize, int expectedSize) {
        // when
        Pageable result = PaginationUtils.toPageable(0, requestedSize, DEFAULT_SIZE, MAX_SIZE, SORT);

        // then
        assertThat(result.getPageSize()).isEqualTo(expectedSize);
    }

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {
            "null, DESC",
            "ASC,  ASC"
    })
    @DisplayName("resolveDirection - заданное направление или дефолт")
    void resolveDirection_shouldUseGivenOrDefault(Sort.Direction direction, Sort.Direction expected) {
        // when & then
        assertThat(PaginationUtils.resolveDirection(direction, Sort.Direction.DESC)).isEqualTo(expected);
    }
}
