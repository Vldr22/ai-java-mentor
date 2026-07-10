package com.aijavamentor.utils;

import lombok.experimental.UtilityClass;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Objects;

/**
 * Резолв параметров пагинации и сортировки из запроса: подстановка дефолтов,
 * проверка допустимого размера страницы, сборка {@link Pageable}.
 */
@UtilityClass
public class PaginationUtils {

    public Pageable toPageable(Integer page, Integer size, int defaultSize, int maxSize, Sort sort) {
        return PageRequest.of(resolvePage(page), resolveSize(size, defaultSize, maxSize), sort);
    }

    public Sort.Direction resolveDirection(Sort.Direction direction, Sort.Direction defaultDirection) {
        return Objects.requireNonNullElse(direction, defaultDirection);
    }

    private int resolvePage(Integer page) {
        if (page == null || page < 0) {
            return 0;
        }

        return page;
    }

    private int resolveSize(Integer size, int defaultSize, int maxSize) {
        if (size == null) {
            return defaultSize;
        }

        if (size < 1) {
            return 1;
        }

        if (size > maxSize) {
            return maxSize;
        }

        return size;
    }
}